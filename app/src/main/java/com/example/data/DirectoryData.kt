package com.example.data

/**
 * Offline-bundled verified Philippine emergency animal welfare & LGU veterinary directory,
 * PH regions/provinces, low-cost kapon/vet map pins, and RA 8485 / RA 10631 educational guides.
 */
object DirectoryData {
  val emergencyHotlines: List<EmergencyHotline> = listOf(
    EmergencyHotline(
      id = "ph_911",
      name = "Philippine National Emergency",
      area = "Nationwide",
      category = "Emergency",
      phone = "911",
      hours = "24/7",
    ),
    EmergencyHotline(
      id = "paws_ph",
      name = "PAWS Philippines (Cruelty & Rescue Info)",
      area = "Quezon City / Nationwide",
      category = "NGO Rescue",
      phone = "(02) 8475-1688",
      hours = "Mon–Sat, 9AM–5PM",
    ),
    EmergencyHotline(
      id = "qc_vet",
      name = "Quezon City Veterinary Department",
      area = "Quezon City",
      category = "City Vet / LGU",
      phone = "(02) 8988-4242",
      hours = "Mon–Fri, 8AM–5PM",
    ),
    EmergencyHotline(
      id = "mnl_vib",
      name = "Manila Veterinary Inspection Board",
      area = "City of Manila",
      category = "City Vet / LGU",
      phone = "(02) 8254-3056",
      hours = "Mon–Fri, 8AM–5PM",
    ),
    EmergencyHotline(
      id = "mkt_vet",
      name = "Makati Veterinary Services Office",
      area = "Makati City",
      category = "City Vet / LGU",
      phone = "(02) 8899-8931",
      hours = "Mon–Fri, 8AM–5PM",
    ),
    EmergencyHotline(
      id = "cebu_dvmf",
      name = "Cebu City DVMF",
      area = "Cebu City",
      category = "City Vet / LGU",
      phone = "(032) 401-0418",
      hours = "Mon–Fri, 8AM–5PM",
    ),
    EmergencyHotline(
      id = "davao_vet",
      name = "Davao City Veterinarian's Office",
      area = "Davao City",
      category = "City Vet / LGU",
      phone = "(082) 241-1000",
      hours = "Mon–Fri, 8AM–5PM",
    ),
    EmergencyHotline(
      id = "cara_ph",
      name = "CARA Welfare Philippines",
      area = "Mandaluyong / Metro Manila",
      category = "NGO Rescue",
      phone = "(02) 8532-3340",
      hours = "Mon–Sat, 9AM–5PM",
    ),
  )

  val phRegions: List<String> = listOf(
    "NCR (Metro Manila)",
    "CALABARZON (Region IV-A)",
    "Central Luzon (Region III)",
    "Central Visayas (Region VII)",
    "Davao Region (Region XI)",
    "Western Visayas (Region VI)",
    "Ilocos Region (Region I)",
  )

  val partnerMapPins: List<PartnerMapPin> = listOf(
    PartnerMapPin(
      id = "pin_qc_vet",
      name = "QC Veterinary Department & Kapon",
      category = "Kapon / LGU",
      address = "Gate 2, Quezon City Hall Compound",
      lat = 14.65,
      lng = 121.05,
      xFraction = 0.56f,
      yFraction = 0.28f,
      details = "Free anti-rabies vaccination & scheduled low-cost kapon drives for QC residents.",
    ),
    PartnerMapPin(
      id = "pin_paws",
      name = "PAWS Animal Rehabilitation Center",
      category = "Shelter",
      address = "Aurora Blvd, Loyola Heights, QC",
      lat = 14.63,
      lng = 121.08,
      xFraction = 0.72f,
      yFraction = 0.36f,
      details = "Verified partner shelter, adoption visits, and low-cost spay/neuter clinic.",
    ),
    PartnerMapPin(
      id = "pin_mnl_vib",
      name = "Manila Vet Inspection Board",
      category = "Kapon / LGU",
      address = "Vitas, Tondo, Manila",
      lat = 14.62,
      lng = 120.96,
      xFraction = 0.28f,
      yFraction = 0.44f,
      details = "LGU animal welfare coordination & rabies control unit.",
    ),
    PartnerMapPin(
      id = "pin_makati",
      name = "Makati Vet Clinic & Adoption Desk",
      category = "Vet Clinic",
      address = "Brgy. Poblacion, Makati City",
      lat = 14.56,
      lng = 121.03,
      xFraction = 0.48f,
      yFraction = 0.66f,
      details = "Emergency triage partner & weekday checkups for community rescues.",
    ),
    PartnerMapPin(
      id = "pin_pasig",
      name = "Kapitolyo Rescue Hub & Pantry",
      category = "Shelter",
      address = "Brgy. Kapitolyo, Pasig City",
      lat = 14.57,
      lng = 121.06,
      xFraction = 0.65f,
      yFraction = 0.60f,
      details = "24/7 dry kibble pantry drop-off & foster transport staging point.",
    ),
  )

  val eduGuides: List<EduGuide> = listOf(
    EduGuide(
      id = "ra8485",
      tag = "RA 8485 / RA 10631",
      titleEn = "Philippine Animal Welfare Act",
      titleFil = "Batas sa Kapakanan ng Hayop (RA 8485 / 10631)",
      bodyEn = "Amended by RA 10631, Philippine law strictly prohibits torture, neglect, dog meat trading, and abandonment. Violations carry fines up to ₱250,000 and imprisonment.",
      bodyFil = "Sa ilalim ng RA 8485 at RA 10631, mahigpit na ipinagbabawal ang pagmamaltrato, pagpapabaya, pagbebenta ng karne ng aso, at pag-abandona sa mga alagang hayop.",
    ),
    EduGuide(
      id = "cruelty_report",
      tag = "Cruelty Response",
      titleEn = "How to Report Animal Cruelty Safely",
      titleFil = "Tamang Proseso ng Pag-report ng Cruelty",
      bodyEn = "1) Ensure your personal safety first. 2) Document date, barangay, and clear photos/video without confronting suspects. 3) File with Barangay Officials, PNP Women & Children/Animal Desk, City Vet, or PAWS.",
      bodyFil = "1) Tiyakin muna ang sariling kaligtasan. 2) Kumuha ng malinaw na larawan, petsa, at barangay landmark. 3) I-report sa Barangay Hall, PNP Desk, City Vet Office, o PAWS.",
    ),
    EduGuide(
      id = "first_aid",
      tag = "First Aid",
      titleEn = "Street First Aid for Injured Strays",
      titleFil = "First Aid para sa Sugatang Stray",
      bodyEn = "Approach calmly from the side, use a clean towel or cardboard box for transport, keep wounds covered lightly, offer small sips of clean water, and never give human painkillers (like paracetamol/ibuprofen).",
      bodyFil = "Lumapit nang dahan-dahan, gumamit ng malinis na tuwalya o karton sa paglipat, magbigay ng kaunting tubig, at huwag kailanman magpainom ng gamot ng tao.",
    ),
    EduGuide(
      id = "responsible_care",
      tag = "Pet Care",
      titleEn = "Responsible Aspin & Puspin Ownership",
      titleFil = "Responsableng Pag-aalaga ng Aspin at Puspin",
      bodyEn = "Keep pets indoors or securely leashed, schedule annual anti-rabies vaccines under RA 9482 (Anti-Rabies Act), deworm regularly, and prioritize kapon (spay/neuter) to help reduce stray populations.",
      bodyFil = "Panatilihing ligtas sa loob ng bakuran, ipa-bakuna ng anti-rabies taon-taon (RA 9482), regular na deworming, at ipa-kapon upang maiwasan ang pagdami ng stray.",
    ),
  )

  val quickChatReplies = listOf(
    "Available pa po ba?",
    "On the way na po to location.",
    "Safe & rescued — heading to vet.",
    "Pwede po mag-schedule ng visit?",
  )

  val verificationStandards = listOf(
    "SEC-registered animal welfare NGO or accredited LGU City Veterinary Office",
    "Valid Bureau of Animal Industry (BAI) Animal Welfare Facility registration",
    "Two community steward references & documented veterinary clinic partner",
    "Zero tolerance for cruelty media, scam donation drives, or false alerts",
  )
}
