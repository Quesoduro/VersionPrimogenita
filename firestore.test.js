const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_cumana_1";
const BOB_UID = "bob_cumana_2";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot access Primogénita collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("businesses").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("sector_schedules").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("community_posts").where("visibility", "==", "PUBLIC").get());
});

test("Businesses support owner create/update/delete and block cross-user tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("businesses").doc("biz_user_1").set({
      ownerId: ALICE_UID,
      name: "Empanadas Doña Carmen",
      category: "COMIDA",
      sector: "San Luis",
      address: "Av. Costanera, esquina calle 2",
      lat: 10.464,
      lng: -64.201,
      hoursSummary: "Abierto · 6:30 a. m. – 12:30 p. m.",
      weeklyHours: "Lun–Dom: 6:30 a. m. – 12:30 p. m.",
      openNow: true,
      onDuty: false,
      whatsapp: "584148009988",
      phone: "04148009988",
      paymentMethods: "Pago Móvil,USD,Efectivo",
      pagoMovilData: "Banesco (0134)|0414-8009988|V-14556677",
      catalogPreview: "Empanada de cazón::$1.20||Malta fría::$1.00",
      description: "Las mejores empanadas orientales recién hechas.",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Filtered query succeeds, unfiltered fails
  await assertSucceeds(bobDb.collection("businesses").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("businesses").get());

  // Owner partial update succeeds
  await assertSucceeds(
    aliceDb.collection("businesses").doc("biz_user_1").update({
      name: "Empanadas Doña Carmen Express",
      openNow: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot update or delete Alice's business
  await assertFails(
    bobDb.collection("businesses").doc("biz_user_1").update({
      name: "Hijack",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("businesses").doc("biz_user_1").delete());

  // Coordinates outside Sucre bounds rejected
  await assertFails(
    aliceDb.collection("businesses").doc("biz_far").set({
      ownerId: ALICE_UID,
      name: "Lejos",
      category: "TIENDA",
      sector: "Otro",
      address: "Otro lado",
      lat: 40.0,
      lng: -3.0,
      hoursSummary: "24h",
      weeklyHours: "24h",
      openNow: true,
      onDuty: false,
      whatsapp: "584148009988",
      phone: "04148009988",
      paymentMethods: "Efectivo",
      description: "Fuera de rango",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Sector schedules allow community status updates with immutable sectorName", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("sector_schedules").doc("san_luis").set({
      sectorName: "San Luis",
      waterStatus: "ACTIVO",
      waterNote: "Llegó a las 6:00 a. m.",
      powerStatus: "ACTIVO",
      powerNote: "Sin fallas reportadas",
      gasNote: "Jornada quincenal sábados",
      reporterId: ALICE_UID,
      reporterName: "María",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Neighbor Bob can update current utility status
  await assertSucceeds(
    bobDb.collection("sector_schedules").doc("san_luis").update({
      waterStatus: "CORTE",
      waterNote: "Bajó la presión a la 1:00 p. m.",
      reporterId: BOB_UID,
      reporterName: "Luis",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Changing sectorName or deleting is forbidden
  await assertFails(
    bobDb.collection("sector_schedules").doc("san_luis").update({
      sectorName: "Otro sector",
      reporterId: BOB_UID,
      reporterName: "Luis",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("sector_schedules").doc("san_luis").delete());
});

test("Community posts, reviews, and user data remain isolated", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "María Gómez",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("community_posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "María",
      postType: "EVENTO",
      sector: "San Luis",
      title: "Feria gastronómica",
      body: "Este sábado frente a la playa.",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(bobDb.collection("community_posts").doc("post_1").delete());
});

test("News reactions and comments enforce owner isolation and deterministic reaction IDs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 4000);

  // Unauthenticated cannot read
  await assertFails(unauthDb.collection("news_reactions").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("news_comments").where("visibility", "==", "PUBLIC").get());

  // Valid deterministic like ID
  await assertSucceeds(
    aliceDb.collection("news_reactions").doc(`news_1_${ALICE_UID}`).set({
      authorId: ALICE_UID,
      newsId: "news_1",
      visibility: "PUBLIC",
      createdAt: created,
    })
  );

  // Mismatched ID rejected
  await assertFails(
    aliceDb.collection("news_reactions").doc("bad_id").set({
      authorId: ALICE_UID,
      newsId: "news_1",
      visibility: "PUBLIC",
      createdAt: created,
    })
  );

  // Bob can list PUBLIC reactions but cannot delete Alice's
  await assertSucceeds(bobDb.collection("news_reactions").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("news_reactions").doc(`news_1_${ALICE_UID}`).delete());

  // Alice creates a comment
  await assertSucceeds(
    aliceDb.collection("news_comments").doc("cmt_1").set({
      authorId: ALICE_UID,
      authorName: "María Gómez",
      newsId: "news_1",
      comment: "Excelente información para los vecinos.",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob cannot edit or delete Alice's comment
  await assertFails(
    bobDb.collection("news_comments").doc("cmt_1").update({
      comment: "Modificado",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("news_comments").doc("cmt_1").delete());

  // Alice can update and delete her own comment
  await assertSucceeds(
    aliceDb.collection("news_comments").doc("cmt_1").update({
      comment: "Muy útil, gracias por avisar.",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(aliceDb.collection("news_comments").doc("cmt_1").delete());
});

test("Community reactions enforce deterministic IDs and cross-user safety", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 3000);

  await assertFails(unauthDb.collection("community_reactions").where("visibility", "==", "PUBLIC").get());

  await assertSucceeds(
    aliceDb.collection("community_reactions").doc(`post_abc_${ALICE_UID}`).set({
      authorId: ALICE_UID,
      postId: "post_abc",
      visibility: "PUBLIC",
      createdAt: created,
    })
  );

  await assertFails(
    aliceDb.collection("community_reactions").doc("wrong_doc_id").set({
      authorId: ALICE_UID,
      postId: "post_abc",
      visibility: "PUBLIC",
      createdAt: created,
    })
  );

  await assertSucceeds(bobDb.collection("community_reactions").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("community_reactions").doc(`post_abc_${ALICE_UID}`).delete());
  await assertSucceeds(aliceDb.collection("community_reactions").doc(`post_abc_${ALICE_UID}`).delete());
});

test("Price, transit, station, cultural events, and promotions enforce valid schemas", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("price_reports").doc("pr_1").set({
      authorId: ALICE_UID,
      authorName: "María",
      category: "ABASTOS",
      productName: "Harina PAN 1kg",
      storeName: "Abasto El Sol",
      sector: "Centro",
      priceUsd: 1.1,
      priceBs: 60.0,
      note: "Precio en efectivo",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(bobDb.collection("price_reports").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("price_reports").doc("pr_1").delete());

  await assertSucceeds(
    aliceDb.collection("station_reports").doc("es_san_luis").set({
      stationName: "E/S San Luis",
      stationType: "GASOLINA",
      sector: "San Luis",
      lat: 10.464,
      lng: -64.201,
      status: "COLA_CORTA",
      note: "Pasando rápido",
      reporterId: ALICE_UID,
      reporterName: "María",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    bobDb.collection("station_reports").doc("es_san_luis").update({
      status: "SIN_COLA",
      note: "Fluyendo libre",
      reporterId: BOB_UID,
      reporterName: "Luis",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    aliceDb.collection("transit_reports").doc("tr_1").set({
      authorId: ALICE_UID,
      authorName: "María",
      routeName: "San Luis - Centro",
      routeType: "BUSETA",
      reportType: "TARIFA",
      fareBs: 25,
      note: "Unidades saliendo cada 10 min",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("cultural_events").doc("ev_1").set({
      authorId: ALICE_UID,
      authorName: "María",
      category: "CULTURA",
      title: "Concierto en Parque Ayacucho",
      venue: "Parque Ayacucho",
      sector: "Centro",
      eventDateText: "Sábado 5:00 p. m.",
      eventMillis: Date.now() + 86400000,
      description: "Actividad cultural abierta.",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("business_promotions").doc("promo_1").set({
      businessId: "biz_1",
      ownerId: ALICE_UID,
      ownerName: "María",
      title: "Combo desayuno",
      description: "2 empanadas + malta",
      priceRef: "$3.00",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tour_progress").doc("castillo").set({
      spotId: "castillo",
      visited: true,
      updatedAt: created,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tour_progress").doc("castillo").get());
});

test("Private 1-to-1 chats block outsiders and allow participants", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const carolDb = testEnv.authenticatedContext("carol_outsider").firestore();
  const created = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("chats").doc("chat_1").set({
      participants: [ALICE_UID, BOB_UID],
      ownerName: "Luis",
      peerName: "María",
      contextType: "CLASSIFIED",
      contextId: "ad_1",
      contextTitle: "Bomba de agua 1HP",
      lastMessage: "Te ofrezco $45",
      lastSenderId: ALICE_UID,
      offerAmount: "$45",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(bobDb.collection("chats").doc("chat_1").get());
  await assertFails(carolDb.collection("chats").doc("chat_1").get());

  await assertSucceeds(
    bobDb.collection("chats").doc("chat_1").collection("messages").doc("msg_1").set({
      senderId: BOB_UID,
      senderName: "Luis",
      text: "Acepto $48 y entregamos en el Centro",
      offerAmount: "$48",
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    carolDb.collection("chats").doc("chat_1").collection("messages").doc("msg_2").set({
      senderId: "carol_outsider",
      senderName: "Carol",
      text: "Intrusa",
      createdAt: new Date(Date.now() - 500),
    })
  );
});

test("Moderation reports isolate users and allow moderator resolution", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const modDb = testEnv.authenticatedContext("mod_1", { email: "jorgemiguelkhayami@gmail.com", email_verified: true }).firestore();
  const created = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("moderation_reports").doc("rep_1").set({
      reporterId: ALICE_UID,
      reporterName: "María",
      targetType: "COMMUNITY_POST",
      targetId: "post_1",
      targetLabel: "Post sospechoso",
      reason: "INFO_FALSA",
      details: "No coincide con la realidad",
      status: "OPEN",
      resolutionNote: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(bobDb.collection("moderation_reports").doc("rep_1").get());
  await assertFails(
    aliceDb.collection("moderation_reports").doc("rep_1").update({
      status: "RESOLVED",
      resolutionNote: "Self-resolve blocked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(modDb.collection("moderation_reports").doc("rep_1").get());
  await assertSucceeds(
    modDb.collection("moderation_reports").doc("rep_1").update({
      status: "RESOLVED",
      resolutionNote: "Revisado y atendido",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Public profiles, market listings, community comments, global chat, and DIRECT/MARKET chats work safely", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const modDb = testEnv.authenticatedContext("mod_1", { email: "jorgemiguelkhayami@gmail.com", email_verified: true }).firestore();
  const created = new Date(Date.now() - 3000);

  // Public profile: owner creates with empty badge, Bob reads, Alice cannot self-badge
  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "María Gómez",
      occupation: "Diseñadora",
      bio: "Cumaná centro",
      badge: "",
      visibility: "PUBLIC",
      updatedAt: created,
    })
  );
  await assertSucceeds(bobDb.collection("public_profiles").doc(ALICE_UID).get());
  await assertFails(
    aliceDb.collection("public_profiles").doc(ALICE_UID).update({
      badge: "Verificado",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    modDb.collection("public_profiles").doc(ALICE_UID).update({
      badge: "Colaboradora",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Market listing CRUD
  await assertSucceeds(
    aliceDb.collection("market_listings").doc("mk_1").set({
      authorUid: ALICE_UID,
      authorName: "María",
      type: "PRODUCT",
      title: "Licuadora Oster",
      description: "En perfecto estado",
      priceUsd: 35,
      zone: "San Luis",
      whatsapp: "584148001122",
      status: "ACTIVE",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(bobDb.collection("market_listings").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("market_listings").doc("mk_1").delete());

  // Community comments & photoDataUrl post
  await assertSucceeds(
    aliceDb.collection("community_posts").doc("post_photo").set({
      authorId: ALICE_UID,
      authorName: "María",
      postType: "FOTO",
      sector: "Centro",
      title: "Atardecer en Cumaná",
      body: "Desde el castillo.",
      photoDataUrl: "data:image/jpeg;base64,/9j/4AAQ",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    bobDb.collection("community_comments").doc("cc_1").set({
      postId: "post_photo",
      authorUid: BOB_UID,
      authorName: "Luis",
      text: "Hermosa foto",
      visibility: "PUBLIC",
      createdAt: created,
    })
  );
  await assertFails(aliceDb.collection("community_comments").doc("cc_1").delete());
  await assertSucceeds(bobDb.collection("community_comments").doc("cc_1").delete());

  // Global chat
  await assertSucceeds(
    aliceDb.collection("global_chat").doc("gc_1").set({
      authorUid: ALICE_UID,
      authorName: "María",
      authorBadge: "",
      text: "Buenas tardes vecinos de Cumaná",
      visibility: "PUBLIC",
      createdAt: created,
    })
  );
  await assertSucceeds(bobDb.collection("global_chat").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("global_chat").doc("gc_1").delete());

  // DIRECT & MARKET chats
  await assertSucceeds(
    bobDb.collection("chats").doc("chat_direct_1").set({
      participants: [ALICE_UID, BOB_UID],
      ownerName: "María",
      peerName: "Luis",
      contextType: "DIRECT",
      contextId: ALICE_UID,
      contextTitle: "Chat privado",
      lastMessage: "Hola María",
      lastSenderId: BOB_UID,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    bobDb.collection("chats").doc("chat_market_1").set({
      participants: [ALICE_UID, BOB_UID],
      ownerName: "María",
      peerName: "Luis",
      contextType: "MARKET",
      contextId: "mk_1",
      contextTitle: "Licuadora Oster",
      lastMessage: "Sigue disponible?",
      lastSenderId: BOB_UID,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Enhancements: MARKET favorites, typing/read maps, global reactions/pins, gated ratings, history, boats, and tech availability", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const carolDb = testEnv.authenticatedContext("carol_outsider").firestore();
  const modDb = testEnv.authenticatedContext("mod_1", { email: "jorgemiguelkhayami@gmail.com", email_verified: true }).firestore();
  const created = new Date(Date.now() - 4000);
  const nowTs = new Date(Date.now() - 500);

  // MARKET_LISTING favorite
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("mk_fav_1").set({
      itemId: "mk_fav_1",
      itemType: "MARKET_LISTING",
      createdAt: created,
    })
  );

  // Global chat: Alice posts unpinned, Bob cannot pin, Bob can react, Moderator can pin
  await assertSucceeds(
    aliceDb.collection("global_chat").doc("gc_enh_1").set({
      authorUid: ALICE_UID,
      authorName: "María",
      text: "Tráfico fluido por Av. Perimetral @Luis",
      mentions: ["Luis"],
      pinned: false,
      visibility: "PUBLIC",
      createdAt: created,
    })
  );
  await assertFails(bobDb.collection("global_chat").doc("gc_enh_1").update({ pinned: true }));
  await assertSucceeds(bobDb.collection("global_chat").doc("gc_enh_1").update({ reactions: { "👍": [BOB_UID] } }));
  await assertSucceeds(modDb.collection("global_chat").doc("gc_enh_1").update({ pinned: true }));

  // Chat typingBy / lastReadBy: only own UID key may be modified
  await assertSucceeds(
    aliceDb.collection("chats").doc("chat_mk_rate").set({
      participants: [ALICE_UID, BOB_UID],
      ownerName: "Luis",
      peerName: "María",
      contextType: "MARKET",
      contextId: "mk_1",
      contextTitle: "Bici playera",
      lastMessage: "Está disponible?",
      lastSenderId: ALICE_UID,
      lastReadBy: { [ALICE_UID]: created },
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    bobDb.collection("chats").doc("chat_mk_rate").update({
      lastReadBy: { [ALICE_UID]: created, [BOB_UID]: nowTs },
      typingBy: { [BOB_UID]: nowTs },
      updatedAt: nowTs,
    })
  );
  await assertFails(
    bobDb.collection("chats").doc("chat_mk_rate").update({
      typingBy: { [ALICE_UID]: nowTs },
      updatedAt: nowTs,
    })
  );

  // Market rating: blocked for non-participant or non-MARKET chat, allowed for participant in MARKET chat
  await assertFails(
    carolDb.collection("market_ratings").doc(`chat_mk_rate_carol_outsider`).set({
      chatId: "chat_mk_rate",
      listingId: "mk_1",
      raterUid: "carol_outsider",
      targetUid: BOB_UID,
      raterName: "Carol",
      rating: 5,
      comment: "Sin chat no debería",
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
  await assertSucceeds(
    aliceDb.collection("market_ratings").doc(`chat_mk_rate_${ALICE_UID}`).set({
      chatId: "chat_mk_rate",
      listingId: "mk_1",
      raterUid: ALICE_UID,
      targetUid: BOB_UID,
      raterName: "María",
      rating: 5,
      comment: "Excelente trato",
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );

  // Service history
  await assertSucceeds(
    aliceDb.collection("service_history").doc("sh_1").set({
      sectorId: "centro",
      sectorName: "Centro",
      serviceType: "AGUA",
      status: "CORTE",
      dayKey: "2026-12-26",
      note: "Sin servicio desde la mañana",
      authorUid: ALICE_UID,
      authorName: "María",
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
  await assertFails(bobDb.collection("service_history").doc("sh_1").delete());

  // Boat live reports
  await assertSucceeds(
    aliceDb.collection("boat_reports").doc("br_1").set({
      routeName: "Mochima ↔ Playa Blanca",
      boatOrOperator: "Peñero El Delfín",
      departureText: "9:30 a. m.",
      status: "SALIENDO",
      fareRef: "$5",
      note: "4 cupos disponibles",
      authorUid: ALICE_UID,
      authorName: "María",
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
  await assertFails(bobDb.collection("boat_reports").doc("br_1").delete());
  await assertSucceeds(aliceDb.collection("boat_reports").doc("br_1").delete());

  // Technician live availability: owner only
  await assertSucceeds(
    aliceDb.collection("technician_availability").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "María Elec",
      tradeCategory: "ELECTRICISTA",
      zone: "Centro",
      whatsapp: "584148001122",
      note: "Cortocircuitos y tableros",
      availableNow: true,
      visibility: "PUBLIC",
      updatedAt: nowTs,
    })
  );
  await assertSucceeds(bobDb.collection("technician_availability").where("visibility", "==", "PUBLIC").get());
  await assertFails(
    bobDb.collection("technician_availability").doc(ALICE_UID).update({
      availableNow: false,
      updatedAt: nowTs,
    })
  );
});

test("First-time get on nonexistent docs, full direct chat flow, comment replies, and comment likes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const carolDb = testEnv.authenticatedContext("carol_outsider").firestore();
  const created = new Date(Date.now() - 4000);
  const nowTs = new Date(Date.now() - 500);

  // First-time docRef.get() on nonexistent docs must succeed (not PERMISSION_DENIED)
  await assertSucceeds(aliceDb.collection("chats").doc("new_chat_dm_1").get());
  await assertSucceeds(aliceDb.collection("public_profiles").doc(ALICE_UID).get());
  await assertSucceeds(aliceDb.collection("station_reports").doc("new_station_1").get());
  await assertSucceeds(aliceDb.collection("sector_schedules").doc("new_sector_1").get());
  await assertSucceeds(aliceDb.collection("technician_availability").doc(ALICE_UID).get());

  // Full openOrCreateChat flow: get -> set -> message -> dot-notation sendChatMessage update -> peer reply
  const chatRef = aliceDb.collection("chats").doc("new_chat_dm_1");
  const snap = await assertSucceeds(chatRef.get());
  if (!snap.exists) {
    await assertSucceeds(
      chatRef.set({
        participants: [ALICE_UID, BOB_UID],
        ownerName: "Luis",
        peerName: "María",
        contextType: "DIRECT",
        contextId: "direct_" + BOB_UID,
        contextTitle: "Chat con Luis",
        lastMessage: "Hola Luis",
        lastSenderId: ALICE_UID,
        lastReadBy: { [ALICE_UID]: created },
        createdAt: created,
        updatedAt: created,
      })
    );
  }
  await assertSucceeds(
    chatRef.collection("messages").doc("msg_1").set({
      senderId: ALICE_UID,
      senderName: "María",
      text: "Hola Luis",
      createdAt: created,
    })
  );
  // Second message uses dot-notation on lastReadBy & missing typingBy map
  await assertSucceeds(
    chatRef.update({
      lastMessage: "Sigues por ahí?",
      lastSenderId: ALICE_UID,
      [`lastReadBy.${ALICE_UID}`]: nowTs,
      [`typingBy.${ALICE_UID}`]: new Date(0),
      updatedAt: nowTs,
    })
  );
  // Bob can reply and read
  await assertSucceeds(bobDb.collection("chats").doc("new_chat_dm_1").get());
  await assertSucceeds(
    bobDb.collection("chats").doc("new_chat_dm_1").collection("messages").doc("msg_2").set({
      senderId: BOB_UID,
      senderName: "Luis",
      text: "Sí, dime!",
      createdAt: nowTs,
    })
  );
  await assertSucceeds(
    bobDb.collection("chats").doc("new_chat_dm_1").update({
      lastMessage: "Sí, dime!",
      lastSenderId: BOB_UID,
      [`lastReadBy.${BOB_UID}`]: nowTs,
      [`typingBy.${BOB_UID}`]: new Date(0),
      updatedAt: nowTs,
    })
  );
  // Outsider still blocked once chat exists
  await assertFails(carolDb.collection("chats").doc("new_chat_dm_1").get());

  // Comment reply with metadata
  await assertSucceeds(
    aliceDb.collection("community_comments").doc("cc_parent").set({
      postId: "post_1",
      authorUid: ALICE_UID,
      authorName: "María",
      text: "Hay agua en el centro?",
      visibility: "PUBLIC",
      createdAt: created,
    })
  );
  await assertSucceeds(
    bobDb.collection("community_comments").doc("cc_reply").set({
      postId: "post_1",
      authorUid: BOB_UID,
      authorName: "Luis",
      replyToCommentId: "cc_parent",
      replyToAuthor: "María",
      replyToAuthorUid: ALICE_UID,
      replyToText: "Hay agua en el centro?",
      text: "Sí, llegó temprano hoy",
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );

  // Comment reactions: deterministic ID, public read, block spoof, owner delete only
  await assertSucceeds(
    aliceDb.collection("comment_reactions").doc(`cc_reply_${ALICE_UID}`).set({
      authorId: ALICE_UID,
      commentId: "cc_reply",
      postId: "post_1",
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
  await assertFails(
    aliceDb.collection("comment_reactions").doc("spoof_id").set({
      authorId: ALICE_UID,
      commentId: "cc_reply",
      postId: "post_1",
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
  await assertSucceeds(bobDb.collection("comment_reactions").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("comment_reactions").doc(`cc_reply_${ALICE_UID}`).delete());
  await assertSucceeds(aliceDb.collection("comment_reactions").doc(`cc_reply_${ALICE_UID}`).delete());
});

test("Chat photo/audio notes, lost_and_found, traffic_alerts, community_polls, and poll_votes enforce rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 4000);
  const nowTs = new Date(Date.now() - 500);

  // Setup chat for photo/audio messages
  await assertSucceeds(
    aliceDb.collection("chats").doc("chat_media_1").set({
      participants: [ALICE_UID, BOB_UID],
      ownerName: "Luis",
      peerName: "María",
      contextType: "DIRECT",
      contextId: "direct_media",
      contextTitle: "Chat con Luis",
      lastMessage: "Hola",
      lastSenderId: ALICE_UID,
      createdAt: created,
      updatedAt: created,
    })
  );
  // Photo message with empty text allowed
  await assertSucceeds(
    aliceDb.collection("chats").doc("chat_media_1").collection("messages").doc("m_photo").set({
      senderId: ALICE_UID,
      senderName: "María",
      text: "",
      photoDataUrl: "data:image/jpeg;base64,/9j/4AAQ",
      createdAt: nowTs,
    })
  );
  // Audio message with empty text allowed
  await assertSucceeds(
    bobDb.collection("chats").doc("chat_media_1").collection("messages").doc("m_audio").set({
      senderId: BOB_UID,
      senderName: "Luis",
      text: "",
      audioDataUrl: "data:audio/mp4;base64,AAAAIGZ0eXBtcDQy",
      audioDurationSec: 8,
      createdAt: nowTs,
    })
  );
  // Empty message with no photo and no audio blocked
  await assertFails(
    aliceDb.collection("chats").doc("chat_media_1").collection("messages").doc("m_empty").set({
      senderId: ALICE_UID,
      senderName: "María",
      text: "",
      createdAt: nowTs,
    })
  );

  // Lost & Found CRUD + owner-only status update
  await assertSucceeds(
    aliceDb.collection("lost_and_found").doc("lf_1").set({
      authorUid: ALICE_UID,
      authorName: "María",
      category: "MASCOTA",
      title: "Perro perdido en San Luis",
      description: "Mestizo marrón con collar azul.",
      zone: "San Luis",
      contactWa: "584148001122",
      status: "ACTIVO",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(bobDb.collection("lost_and_found").where("visibility", "==", "PUBLIC").get());
  await assertFails(
    bobDb.collection("lost_and_found").doc("lf_1").update({
      status: "RESUELTO",
      updatedAt: nowTs,
    })
  );
  await assertFails(bobDb.collection("lost_and_found").doc("lf_1").delete());
  await assertSucceeds(
    aliceDb.collection("lost_and_found").doc("lf_1").update({
      status: "RESUELTO",
      updatedAt: nowTs,
    })
  );

  // Traffic / Rain / High Tide alerts + coordinate bounds
  await assertSucceeds(
    aliceDb.collection("traffic_alerts").doc("ta_1").set({
      authorUid: ALICE_UID,
      authorName: "María",
      alertType: "LLUVIA",
      severity: "ALTA",
      sector: "Centro",
      description: "Calle inundada cerca del mercado.",
      lat: 10.4600,
      lng: -64.1850,
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
  await assertFails(
    aliceDb.collection("traffic_alerts").doc("ta_far").set({
      authorUid: ALICE_UID,
      authorName: "María",
      alertType: "TRAFICO",
      severity: "LEVE",
      sector: "Centro",
      description: "Fuera de rango",
      lat: 25.0,
      lng: -80.0,
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
  await assertSucceeds(bobDb.collection("traffic_alerts").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("traffic_alerts").doc("ta_1").delete());

  // Community polls + deterministic poll_votes
  await assertSucceeds(
    aliceDb.collection("community_polls").doc("poll_1").set({
      authorUid: ALICE_UID,
      authorName: "María",
      question: "Cuando hacemos jornada de limpieza?",
      sector: "San Luis",
      options: ["Sabado", "Domingo"],
      visibility: "PUBLIC",
      createdAt: created,
    })
  );
  await assertSucceeds(
    bobDb.collection("poll_votes").doc(`poll_1_${BOB_UID}`).set({
      authorId: BOB_UID,
      pollId: "poll_1",
      optionIndex: 0,
      visibility: "PUBLIC",
      updatedAt: created,
    })
  );
  // Owner can switch vote
  await assertSucceeds(
    bobDb.collection("poll_votes").doc(`poll_1_${BOB_UID}`).set({
      authorId: BOB_UID,
      pollId: "poll_1",
      optionIndex: 1,
      visibility: "PUBLIC",
      updatedAt: nowTs,
    })
  );
  // Spoofed vote ID rejected
  await assertFails(
    bobDb.collection("poll_votes").doc("poll_1_spoof").set({
      authorId: BOB_UID,
      pollId: "poll_1",
      optionIndex: 0,
      visibility: "PUBLIC",
      updatedAt: nowTs,
    })
  );
  // Cross-user delete blocked
  await assertFails(aliceDb.collection("poll_votes").doc(`poll_1_${BOB_UID}`).delete());
  await assertSucceeds(bobDb.collection("poll_votes").doc(`poll_1_${BOB_UID}`).delete());
  await assertFails(bobDb.collection("community_polls").doc("poll_1").delete());
  await assertSucceeds(aliceDb.collection("community_polls").doc("poll_1").delete());
});

test("Medicine stock, beach reports, civic schedule categories, rentals/swaps, and global chat sector enforce rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const modDb = testEnv.authenticatedContext("mod_1", { email: "jorgemiguelkhayami@gmail.com", email_verified: true }).firestore();
  const created = new Date(Date.now() - 3000);
  const nowTs = new Date(Date.now() - 500);

  // medicine_reports: valid create, list, block invalid status, block cross-user delete, allow owner/mod delete
  await assertSucceeds(
    aliceDb.collection("medicine_reports").doc("med_1").set({
      authorUid: ALICE_UID,
      authorName: "María",
      medicineName: "Losartan 50mg",
      pharmacyName: "Farmatodo San Luis",
      sector: "San Luis",
      priceUsd: 2.5,
      priceBs: 137.0,
      stockStatus: "DISPONIBLE",
      note: "Quedan varias cajas",
      visibility: "PUBLIC",
      createdAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("medicine_reports").doc("med_bad").set({
      authorUid: ALICE_UID,
      authorName: "María",
      medicineName: "Acetaminofen",
      pharmacyName: "Farmacia Central",
      sector: "Centro",
      priceUsd: 1.0,
      priceBs: 54.8,
      stockStatus: "INVALIDO",
      note: "",
      visibility: "PUBLIC",
      createdAt: created,
    })
  );
  await assertSucceeds(bobDb.collection("medicine_reports").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("medicine_reports").doc("med_1").delete());
  await assertSucceeds(modDb.collection("medicine_reports").doc("med_1").delete());

  // beach_reports: enforce cleanlinessRating 1..5, block cross-user delete
  await assertSucceeds(
    aliceDb.collection("beach_reports").doc("brp_1").set({
      beachId: "playa_blanca",
      beachName: "Playa Blanca",
      authorUid: ALICE_UID,
      authorName: "María",
      cleanlinessRating: 5,
      parkingInfo: "Amplio $2",
      toldoPriceUsd: 15,
      lunchPriceUsd: 10,
      note: "Agua cristalina hoy",
      visibility: "PUBLIC",
      createdAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("beach_reports").doc("brp_bad").set({
      beachId: "playa_blanca",
      beachName: "Playa Blanca",
      authorUid: ALICE_UID,
      authorName: "María",
      cleanlinessRating: 6,
      parkingInfo: "Amplio",
      toldoPriceUsd: 15,
      lunchPriceUsd: 10,
      note: "Fuera de rango",
      visibility: "PUBLIC",
      createdAt: created,
    })
  );
  await assertSucceeds(bobDb.collection("beach_reports").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("beach_reports").doc("brp_1").delete());
  await assertSucceeds(aliceDb.collection("beach_reports").doc("brp_1").delete());

  // cultural_events with civic/outage categories
  await assertSucceeds(
    aliceDb.collection("cultural_events").doc("ev_gas").set({
      authorId: ALICE_UID,
      authorName: "María",
      category: "JORNADA_GAS",
      title: "Jornada de gas sector Brasil",
      venue: "Cancha techada",
      sector: "Brasil",
      eventDateText: "Sábado 7:00 a. m.",
      eventMillis: Date.now() + 86400000,
      description: "Llevar bombona vacía.",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("cultural_events").doc("ev_luz").set({
      authorId: ALICE_UID,
      authorName: "María",
      category: "CORTE_LUZ",
      title: "Mantenimiento eléctrico programado",
      venue: "Circuito San Luis",
      sector: "San Luis",
      eventDateText: "Domingo 8:00 a. m.",
      eventMillis: Date.now() + 172800000,
      description: "Corte estimado 4 horas.",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );

  // market_listings with rental/swap types & acceptsSwap
  await assertSucceeds(
    aliceDb.collection("market_listings").doc("mk_rent").set({
      authorUid: ALICE_UID,
      authorName: "María",
      type: "RENT_ROOM",
      title: "Cuarto amoblado cerca UDO",
      description: "Con wifi y agua constante",
      priceUsd: 80,
      zone: "Cantarrana",
      acceptsSwap: false,
      status: "ACTIVE",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    bobDb.collection("market_listings").doc("mk_swap").set({
      authorUid: BOB_UID,
      authorName: "Luis",
      type: "SWAP",
      title: "Cambio bicicleta por ventilador",
      description: "Bicicleta rin 26 en buen estado",
      priceUsd: 0,
      zone: "Centro",
      acceptsSwap: true,
      status: "ACTIVE",
      visibility: "PUBLIC",
      createdAt: nowTs,
      updatedAt: nowTs,
    })
  );

  // global_chat with optional sector tag
  await assertSucceeds(
    aliceDb.collection("global_chat").doc("gc_sec_1").set({
      authorUid: ALICE_UID,
      authorName: "María",
      authorBadge: "",
      sector: "San Luis",
      text: "Cómo está el agua por la playa?",
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
});

test("Private chat images, profile avatar updates (including legacy docs), and global chat photos succeed for normal users", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "vecina@gmail.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "vecino@gmail.com", email_verified: true }).firestore();
  const created = new Date(Date.now() - 3000);
  const nowTs = new Date(Date.now() - 500);
  const sampleDataUrl = "data:image/jpeg;base64," + "A".repeat(160000);

  // Legacy public profile doc without badge field
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("public_profiles").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "María",
      occupation: "Vecina",
      bio: "Cumaná",
      visibility: "PUBLIC",
      updatedAt: created,
    });
  });

  // Owner can update avatar on legacy public profile doc
  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).set(
      {
        uid: ALICE_UID,
        displayName: "María",
        occupation: "Vecina",
        bio: "Cumaná",
        badge: "",
        photoDataUrl: sampleDataUrl,
        visibility: "PUBLIC",
        updatedAt: nowTs,
      },
      { merge: true }
    )
  );

  // Create DIRECT chat thread and send photoDataUrl message without text
  const chatId = `DIRECT_${ALICE_UID}_${BOB_UID}`;
  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).set({
      participants: [ALICE_UID, BOB_UID],
      ownerName: "María",
      peerName: "Luis",
      contextType: "DIRECT",
      contextId: `direct_${BOB_UID}`,
      contextTitle: "Chat con Luis",
      lastMessage: "Foto",
      lastSenderId: ALICE_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_img_1").set({
      senderId: ALICE_UID,
      senderName: "María",
      text: "",
      photoDataUrl: sampleDataUrl,
      createdAt: nowTs,
    })
  );

  // Participant Bob can reply with photoDataUrl
  await assertSucceeds(
    bobDb.collection("chats").doc(chatId).collection("messages").doc("msg_img_2").set({
      senderId: BOB_UID,
      senderName: "Luis",
      text: "",
      photoDataUrl: sampleDataUrl,
      createdAt: new Date(Date.now() - 200),
    })
  );

  // Global chat photo message
  await assertSucceeds(
    aliceDb.collection("global_chat").doc("gc_photo_1").set({
      authorUid: ALICE_UID,
      authorName: "María",
      authorBadge: "",
      sector: "Centro",
      text: "📷 Foto",
      photoDataUrl: sampleDataUrl,
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
});

test("Employer job_offers CRUD, JOB_OFFER chats, and Estado Sucre coordinate boundaries work safely", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const modDb = testEnv.authenticatedContext("mod_1", { email: "jorgemiguelkhayami@gmail.com", email_verified: true }).firestore();
  const created = new Date(Date.now() - 4000);
  const nowTs = new Date(Date.now() - 500);

  // Unauthenticated reads/writes rejected
  await assertFails(unauthDb.collection("job_offers").where("visibility", "==", "PUBLIC").get());
  await assertFails(
    unauthDb.collection("job_offers").doc("job_unauth").set({
      authorUid: ALICE_UID,
      authorName: "María",
      title: "Cajero",
      company: "Café Sucre",
      sector: "Comercio",
      municipality: "Cumaná",
      modality: "Presencial",
      salaryRef: "$180/mes",
      description: "Atención en caja y barra.",
      requirements: "Buena presencia",
      status: "ACTIVA",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Employer creates job offer
  await assertSucceeds(
    aliceDb.collection("job_offers").doc("job_1").set({
      authorUid: ALICE_UID,
      authorName: "María Gómez",
      title: "Barista y Cajero(a)",
      company: "Café Santa Inés",
      sector: "Gastronomía",
      municipality: "Cumaná",
      modality: "Presencial",
      salaryRef: "$180/mes + bono",
      description: "Preparación de café y atención en mostrador.",
      requirements: "Experiencia mínima 6 meses",
      whatsapp: "584148001122",
      status: "ACTIVA",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Public list query succeeds for signed-in users
  await assertSucceeds(bobDb.collection("job_offers").where("visibility", "==", "PUBLIC").get());

  // Cross-user status tamper or delete blocked
  await assertFails(
    bobDb.collection("job_offers").doc("job_1").update({
      status: "CERRADA",
      updatedAt: nowTs,
    })
  );
  await assertFails(bobDb.collection("job_offers").doc("job_1").delete());

  // Owner can close and reopen offer
  await assertSucceeds(
    aliceDb.collection("job_offers").doc("job_1").update({
      status: "CERRADA",
      updatedAt: nowTs,
    })
  );
  await assertSucceeds(
    aliceDb.collection("job_offers").doc("job_1").update({
      status: "ACTIVA",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Applicant can start JOB_OFFER chat with employer
  await assertSucceeds(
    bobDb.collection("chats").doc(`JOB_OFFER_${ALICE_UID}_${BOB_UID}`).set({
      participants: [ALICE_UID, BOB_UID],
      ownerName: "María Gómez",
      peerName: "Luis",
      contextType: "JOB_OFFER",
      contextId: "job_1",
      contextTitle: "Barista y Cajero(a) · Café Santa Inés",
      lastMessage: "Hola, me postulo a la vacante.",
      lastSenderId: BOB_UID,
      createdAt: created,
      updatedAt: nowTs,
    })
  );

  // Moderator can delete abusive job offer
  await assertSucceeds(modDb.collection("job_offers").doc("job_1").delete());

  // Eastern Estado Sucre (Carúpano/Güiria) passes; out-of-state (Caracas) rejected
  await assertSucceeds(
    aliceDb.collection("traffic_alerts").doc("ta_guiria").set({
      authorUid: ALICE_UID,
      authorName: "María Gómez",
      alertType: "LLUVIA",
      severity: "MODERADA",
      sector: "Güiria",
      description: "Lluvia fuerte en la vía nacional de Paria.",
      lat: 10.576,
      lng: -62.299,
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
  await assertFails(
    aliceDb.collection("traffic_alerts").doc("ta_outside").set({
      authorUid: ALICE_UID,
      authorName: "María Gómez",
      alertType: "LLUVIA",
      severity: "MODERADA",
      sector: "Fuera",
      description: "Fuera del estado Sucre.",
      lat: 10.48,
      lng: -66.90,
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
});

test("app_releases allows authenticated reads and restricts latest release writes to verified moderator", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const modDb = testEnv
    .authenticatedContext("mod_uid_1", {
      email: "jorgemiguelkhayami@gmail.com",
      email_verified: true,
    })
    .firestore();
  const nowTs = new Date(Date.now() - 1000);

  // Unauthenticated read denied
  await assertFails(unauthDb.collection("app_releases").doc("latest").get());

  // Non-moderator cannot publish release
  await assertFails(
    aliceDb.collection("app_releases").doc("latest").set({
      latestVersionName: "0.2",
      latestVersionCode: 2,
      minSupportedVersionCode: 1,
      downloadUrl: "https://example.com/primogenita-0.2.apk",
      releaseNotes: "Mejoras beta",
      mandatory: false,
      visibility: "PUBLIC",
      updatedBy: ALICE_UID,
      updatedAt: nowTs,
    })
  );

  // Moderator cannot write non-HTTPS URL
  await assertFails(
    modDb.collection("app_releases").doc("latest").set({
      latestVersionName: "0.2",
      latestVersionCode: 2,
      minSupportedVersionCode: 1,
      downloadUrl: "http://example.com/primogenita-0.2.apk",
      releaseNotes: "Enlace inseguro",
      mandatory: false,
      visibility: "PUBLIC",
      updatedBy: "mod_uid_1",
      updatedAt: nowTs,
    })
  );

  // Moderator can publish valid latest release
  await assertSucceeds(
    modDb.collection("app_releases").doc("latest").set({
      latestVersionName: "0.2",
      latestVersionCode: 2,
      minSupportedVersionCode: 1,
      downloadUrl: "https://example.com/primogenita-0.2.apk",
      releaseNotes: "Corrección de errores y mejoras en Cumaná.",
      mandatory: false,
      visibility: "PUBLIC",
      updatedBy: "mod_uid_1",
      updatedAt: nowTs,
    })
  );

  // Moderator cannot write arbitrary release ID
  await assertFails(
    modDb.collection("app_releases").doc("other_doc").set({
      latestVersionName: "0.3",
      latestVersionCode: 3,
      minSupportedVersionCode: 1,
      downloadUrl: "https://example.com/primogenita-0.3.apk",
      releaseNotes: "Otro doc",
      mandatory: false,
      visibility: "PUBLIC",
      updatedBy: "mod_uid_1",
      updatedAt: nowTs,
    })
  );

  // Signed-in users can read latest release
  await assertSucceeds(aliceDb.collection("app_releases").doc("latest").get());
  await assertSucceeds(aliceDb.collection("app_releases").where("visibility", "==", "PUBLIC").get());

  // Deletes are blocked even for moderator
  await assertFails(modDb.collection("app_releases").doc("latest").delete());
});

test("Chat location pins work within Sucre bounds and reject out-of-state pins", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 4000);
  const nowTs = new Date(Date.now() - 500);

  await assertSucceeds(
    aliceDb.collection("chats").doc("chat_pin_1").set({
      participants: [ALICE_UID, BOB_UID],
      ownerName: "Luis",
      peerName: "María",
      contextType: "DIRECT",
      contextId: "direct_pin",
      contextTitle: "Chat con Luis",
      lastMessage: "📍 Ubicación",
      lastSenderId: ALICE_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid pin message with empty text inside Cumaná/Sucre bounds
  await assertSucceeds(
    aliceDb.collection("chats").doc("chat_pin_1").collection("messages").doc("msg_pin_ok").set({
      senderId: ALICE_UID,
      senderName: "María",
      text: "",
      pinLat: 10.46369,
      pinLng: -64.17330,
      pinLabel: "Plaza Bolívar de Cumaná",
      createdAt: nowTs,
    })
  );

  // Out-of-Sucre pin rejected
  await assertFails(
    bobDb.collection("chats").doc("chat_pin_1").collection("messages").doc("msg_pin_bad").set({
      senderId: BOB_UID,
      senderName: "Luis",
      text: "Fuera",
      pinLat: 40.4168,
      pinLng: -3.7038,
      pinLabel: "Madrid",
      createdAt: nowTs,
    })
  );
});

test("FeatureRepository collections: neighborhood_groups, panic_alerts, confirmations, pet_adoptions, blood, trash, gratitude, shopping_lists, bookings, trade, tour, verification_requests", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const carolDb = testEnv.authenticatedContext("carol_outsider").firestore();
  const modDb = testEnv.authenticatedContext("mod_1", { email: "jorgemiguelkhayami@gmail.com", email_verified: true }).firestore();
  const created = new Date(Date.now() - 4000);
  const nowTs = new Date(Date.now() - 500);

  // 1. neighborhood_groups: create, join, messages gated by membership
  await assertSucceeds(
    aliceDb.collection("neighborhood_groups").doc("grp_1").set({
      name: "Condominio San Luis",
      sector: "San Luis",
      description: "Vecinos del bloque A y B",
      inviteCode: "SLUIS1",
      ownerUid: ALICE_UID,
      ownerName: "María",
      memberUids: [ALICE_UID],
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(bobDb.collection("neighborhood_groups").get());
  await assertFails(
    bobDb.collection("neighborhood_groups").doc("grp_1").collection("messages").doc("gm_0").set({
      senderId: BOB_UID,
      senderName: "Luis",
      text: "Intruso",
      urgent: false,
      createdAt: nowTs,
    })
  );
  await assertSucceeds(
    bobDb.collection("neighborhood_groups").doc("grp_1").update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: nowTs,
    })
  );
  await assertSucceeds(
    bobDb.collection("neighborhood_groups").doc("grp_1").collection("messages").doc("gm_1").set({
      senderId: BOB_UID,
      senderName: "Luis",
      text: "Llegó el agua al bloque B",
      urgent: false,
      createdAt: nowTs,
    })
  );
  await assertFails(carolDb.collection("neighborhood_groups").doc("grp_1").delete());

  // 2. confirmations
  await assertSucceeds(
    aliceDb.collection("confirmations").doc(`TRAFFIC_ALERT_ta1_${ALICE_UID}`).set({
      targetType: "TRAFFIC_ALERT",
      targetId: "ta1",
      authorUid: ALICE_UID,
      authorName: "María",
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );

  // 3. panic_alerts (valid bounds + only owner/mod can deactivate)
  await assertSucceeds(
    aliceDb.collection("panic_alerts").doc("pa_1").set({
      authorUid: ALICE_UID,
      authorName: "María",
      sector: "Centro",
      note: "Necesito ayuda en Plaza Bolívar",
      lat: 10.46369,
      lng: -64.17330,
      active: true,
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
  await assertFails(bobDb.collection("panic_alerts").doc("pa_1").update({ active: false }));
  await assertSucceeds(aliceDb.collection("panic_alerts").doc("pa_1").update({ active: false }));

  // 4. pet_adoptions
  await assertSucceeds(
    aliceDb.collection("pet_adoptions").doc("pet_1").set({
      authorUid: ALICE_UID,
      authorName: "María",
      petName: "Luna",
      species: "PERRO",
      ageLabel: "6 meses",
      sector: "San Luis",
      vaccinesInfo: "Al día",
      shelterName: "Hogar temporal",
      whatsapp: "584148001122",
      description: "Cariñosa y juguetona",
      status: "DISPONIBLE",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );

  // 5. blood_requests
  await assertSucceeds(
    aliceDb.collection("blood_requests").doc("bl_1").set({
      authorUid: ALICE_UID,
      authorName: "María",
      bloodType: "O+",
      patientName: "Juan Pérez",
      hospital: "HUAPA",
      unitsNeeded: 2,
      urgency: "URGENTE",
      whatsapp: "584148001122",
      note: "Banco de sangre HUAPA",
      status: "ACTIVO",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );

  // 6. trash_reports & gratitude_wall
  await assertSucceeds(
    aliceDb.collection("trash_reports").doc("trp_1").set({
      authorUid: ALICE_UID,
      authorName: "María",
      sector: "Brasil",
      dayLabel: "Martes",
      status: "PASO_HOY",
      note: "Pasó a las 9 a. m.",
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
  await assertSucceeds(
    aliceDb.collection("gratitude_wall").doc("gw_1").set({
      authorUid: ALICE_UID,
      authorName: "María",
      recipientName: "Carlos",
      sector: "Centro",
      category: "AYUDA",
      message: "Gracias por ayudar con la batería.",
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );

  // 7. shopping_lists: create & join & update
  await assertSucceeds(
    aliceDb.collection("shopping_lists").doc("sl_1").set({
      ownerUid: ALICE_UID,
      ownerName: "María",
      title: "Mercado semanal",
      items: ["Harina", "Café"],
      checkedItems: [],
      shareCode: "MK1234",
      memberUids: [ALICE_UID],
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    bobDb.collection("shopping_lists").doc("sl_1").update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: nowTs,
    })
  );
  await assertSucceeds(
    bobDb.collection("shopping_lists").doc("sl_1").update({
      items: ["Harina", "Café", "Queso"],
      checkedItems: ["Harina"],
      updatedAt: nowTs,
    })
  );

  // 8. service_bookings, trade_requests, trade_quotes, tour_bookings
  await assertSucceeds(
    aliceDb.collection("service_bookings").doc("sb_1").set({
      businessId: "biz_1",
      businessName: "Barbería Centro",
      providerUid: BOB_UID,
      clientUid: ALICE_UID,
      clientName: "María",
      serviceName: "Corte",
      dateSlot: "Sábado 10:00",
      status: "PENDIENTE",
      note: "",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(carolDb.collection("service_bookings").doc("sb_1").get());

  await assertSucceeds(
    aliceDb.collection("trade_requests").doc("trq_1").set({
      authorUid: ALICE_UID,
      authorName: "María",
      category: "ELECTRICISTA",
      title: "Revisión tablero",
      sector: "Centro",
      description: "Breker principal se cae",
      status: "ABIERTA",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    bobDb.collection("trade_quotes").doc("tqt_1").set({
      requestId: "trq_1",
      requestAuthorUid: ALICE_UID,
      technicianUid: BOB_UID,
      technicianName: "Luis",
      estimatedUsd: 20,
      note: "Voy hoy",
      whatsapp: "584148001122",
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
  await assertSucceeds(
    aliceDb.collection("tour_bookings").doc("tb_1").set({
      authorUid: ALICE_UID,
      authorName: "María",
      targetName: "Playa Blanca",
      bookingType: "PASEO_LANCHA",
      dateText: "Domingo 8:30",
      peopleCount: 4,
      whatsapp: "584148001122",
      note: "Ida y vuelta",
      status: "SOLICITADA",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );

  // 9. verification_requests: user creates PENDING, only moderator approves
  await assertSucceeds(
    aliceDb.collection("verification_requests").doc("vr_1").set({
      applicantUid: ALICE_UID,
      applicantName: "María",
      applicantEmail: "alice@example.com",
      accountType: "COMERCIO",
      businessId: "biz_1",
      businessName: "Empanadas Doña Carmen",
      documentRef: "J-12345678",
      whatsapp: "584148001122",
      status: "PENDING",
      reviewNote: "",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("verification_requests").doc("vr_1").update({
      status: "APPROVED",
      reviewNote: "Self approve",
      updatedAt: nowTs,
    })
  );
  await assertSucceeds(
    modDb.collection("verification_requests").doc("vr_1").update({
      status: "APPROVED",
      reviewNote: "Verificado",
      updatedAt: nowTs,
    })
  );
});

test("Phase 2 Social: friend_requests, friendships, profile_posts/likes/comments, and reels with 10MB cap", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const carolDb = testEnv.authenticatedContext("carol_outsider").firestore();
  const created = new Date(Date.now() - 4000);
  const nowTs = new Date(Date.now() - 500);

  // Friend request + acceptance -> canonical friendship
  await assertSucceeds(
    aliceDb.collection("friend_requests").doc(`${ALICE_UID}_${BOB_UID}`).set({
      fromUid: ALICE_UID,
      fromName: "María",
      fromPhotoDataUrl: "",
      toUid: BOB_UID,
      toName: "Luis",
      status: "PENDING",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(carolDb.collection("friend_requests").doc(`${ALICE_UID}_${BOB_UID}`).get());
  await assertSucceeds(
    bobDb.collection("friend_requests").doc(`${ALICE_UID}_${BOB_UID}`).update({
      status: "ACCEPTED",
      updatedAt: nowTs,
    })
  );
  const pair = [ALICE_UID, BOB_UID].sort().join("_");
  await assertSucceeds(
    bobDb.collection("friendships").doc(pair).set({
      users: [ALICE_UID, BOB_UID].sort(),
      createdAt: nowTs,
    })
  );
  await assertFails(carolDb.collection("friendships").doc(pair).get());

  // Profile wall post, like, comment
  await assertSucceeds(
    aliceDb.collection("profile_posts").doc("pp_1").set({
      authorUid: ALICE_UID,
      authorName: "María",
      text: "Atardecer hermoso en Playa San Luis",
      sector: "San Luis",
      audience: "FRIENDS",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(bobDb.collection("profile_posts").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("profile_posts").doc("pp_1").delete());
  await assertSucceeds(
    bobDb.collection("profile_post_likes").doc(`pp_1_${BOB_UID}`).set({
      postId: "pp_1",
      authorUid: BOB_UID,
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
  await assertSucceeds(
    bobDb.collection("profile_post_comments").doc("ppc_1").set({
      postId: "pp_1",
      authorUid: BOB_UID,
      authorName: "Luis",
      text: "Buena foto!",
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );

  // Reels: <= 10 MB HTTPS succeeds, > 10 MB or HTTP rejected
  await assertSucceeds(
    aliceDb.collection("reels").doc("reel_ok").set({
      authorUid: ALICE_UID,
      authorName: "María",
      caption: "Castillo San Antonio",
      sector: "Santa Inés",
      videoUrl: "https://example.com/reel1.mp4",
      fileSizeBytes: 8 * 1024 * 1024,
      durationSec: 20,
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
  await assertFails(
    aliceDb.collection("reels").doc("reel_big").set({
      authorUid: ALICE_UID,
      authorName: "María",
      caption: "Muy pesado",
      sector: "Centro",
      videoUrl: "https://example.com/big.mp4",
      fileSizeBytes: 12 * 1024 * 1024,
      durationSec: 20,
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
  await assertFails(
    aliceDb.collection("reels").doc("reel_http").set({
      authorUid: ALICE_UID,
      authorName: "María",
      caption: "Inseguro",
      sector: "Centro",
      videoUrl: "http://example.com/reel.mp4",
      fileSizeBytes: 2 * 1024 * 1024,
      durationSec: 10,
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
  await assertSucceeds(
    bobDb.collection("reel_likes").doc(`reel_ok_${BOB_UID}`).set({
      reelId: "reel_ok",
      authorUid: BOB_UID,
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );
});

test("Direct chunked Reels enforce 10 MB cap, chunk ownership, and ready flip", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const modDb = testEnv.authenticatedContext("mod_1", {
    email: "jorgemiguelkhayami@gmail.com",
    email_verified: true,
  }).firestore();
  const nowTs = new Date(Date.now() - 2000);

  // Valid chunked reel starts with ready: false
  await assertSucceeds(
    aliceDb.collection("reels").doc("reel_chunk_ok").set({
      authorUid: ALICE_UID,
      authorName: "María",
      caption: "Playa San Luis",
      sector: "San Luis",
      uploadType: "CHUNKS",
      chunkCount: 2,
      mimeType: "video/mp4",
      fileSizeBytes: 350000,
      durationSec: 12,
      ready: false,
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );

  // Reject > 10 MB or > 55 chunks
  await assertFails(
    aliceDb.collection("reels").doc("reel_chunk_big").set({
      authorUid: ALICE_UID,
      authorName: "María",
      caption: "Too big",
      sector: "Centro",
      uploadType: "CHUNKS",
      chunkCount: 56,
      mimeType: "video/mp4",
      fileSizeBytes: 11 * 1024 * 1024,
      durationSec: 15,
      ready: false,
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );

  // Reject ready: true on create
  await assertFails(
    aliceDb.collection("reels").doc("reel_chunk_skip").set({
      authorUid: ALICE_UID,
      authorName: "María",
      caption: "Skip ready",
      sector: "Centro",
      uploadType: "CHUNKS",
      chunkCount: 1,
      mimeType: "video/mp4",
      fileSizeBytes: 1000,
      durationSec: 5,
      ready: true,
      visibility: "PUBLIC",
      createdAt: nowTs,
    })
  );

  // Owner writes chunks; non-owner blocked
  await assertSucceeds(
    aliceDb.collection("reels").doc("reel_chunk_ok").collection("chunks").doc("0").set({
      authorUid: ALICE_UID,
      index: 0,
      data: "AAAA",
    })
  );
  await assertFails(
    bobDb.collection("reels").doc("reel_chunk_ok").collection("chunks").doc("1").set({
      authorUid: BOB_UID,
      index: 1,
      data: "BBBB",
    })
  );

  // Signed-in user can read chunks
  await assertSucceeds(
    bobDb.collection("reels").doc("reel_chunk_ok").collection("chunks").get()
  );

  // Only owner can flip ready -> true
  await assertFails(
    bobDb.collection("reels").doc("reel_chunk_ok").update({ ready: true })
  );
  await assertSucceeds(
    aliceDb.collection("reels").doc("reel_chunk_ok").update({ ready: true })
  );

  // Non-owner cannot delete chunk or reel; owner/moderator can
  await assertFails(
    bobDb.collection("reels").doc("reel_chunk_ok").collection("chunks").doc("0").delete()
  );
  await assertSucceeds(
    modDb.collection("reels").doc("reel_chunk_ok").collection("chunks").doc("0").delete()
  );
  await assertSucceeds(
    aliceDb.collection("reels").doc("reel_chunk_ok").delete()
  );
});







