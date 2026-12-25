import type { EduGuide, EmergencyHotline, PartnerMapPin } from './models';

export const DirectoryData = {
  emergencyHotlines: [
    {
      id: 'ph_911',
      name: 'Philippine National Emergency',
      area: 'Nationwide',
      category: 'Emergency',
      phone: '911',
      hours: '24/7',
      verified: true,
    },
    {
      id: 'paws_ph',
      name: 'PAWS Philippines (Cruelty & Rescue Info)',
      area: 'Quezon City / Nationwide',
      category: 'NGO Rescue',
      phone: '(02) 8475-1688',
      hours: 'Mon–Sat, 9AM–5PM',
      verified: true,
    },
    {
      id: 'qc_vet',
      name: 'Quezon City Veterinary Department',
      area: 'Quezon City',
      category: 'City Vet / LGU',
      phone: '(02) 8988-4242',
      hours: 'Mon–Fri, 8AM–5PM',
      verified: true,
    },
    {
      id: 'mnl_vib',
      name: 'Manila Veterinary Inspection Board',
      area: 'City of Manila',
      category: 'City Vet / LGU',
      phone: '(02) 8254-3056',
      hours: 'Mon–Fri, 8AM–5PM',
      verified: true,
    },
    {
      id: 'mkt_vet',
      name: 'Makati Veterinary Services Office',
      area: 'Makati City',
      category: 'City Vet / LGU',
      phone: '(02) 8899-8931',
      hours: 'Mon–Fri, 8AM–5PM',
      verified: true,
    },
    {
      id: 'cebu_dvmf',
      name: 'Cebu City DVMF',
      area: 'Cebu City',
      category: 'City Vet / LGU',
      phone: '(032) 401-0418',
      hours: 'Mon–Fri, 8AM–5PM',
      verified: true,
    },
    {
      id: 'davao_vet',
      name: "Davao City Veterinarian's Office",
      area: 'Davao City',
      category: 'City Vet / LGU',
      phone: '(082) 241-1000',
      hours: 'Mon–Fri, 8AM–5PM',
      verified: true,
    },
    {
      id: 'cara_ph',
      name: 'CARA Welfare Philippines',
      area: 'Mandaluyong / Metro Manila',
      category: 'NGO Rescue',
      phone: '(02) 8532-3340',
      hours: 'Mon–Sat, 9AM–5PM',
      verified: true,
    },
  ] as EmergencyHotline[],

  phRegions: [
    'NCR (Metro Manila)',
    'CALABARZON (Region IV-A)',
    'Central Luzon (Region III)',
    'Central Visayas (Region VII)',
    'Davao Region (Region XI)',
    'Western Visayas (Region VI)',
    'Ilocos Region (Region I)',
  ],

  partnerMapPins: [
    {
      id: 'pin_qc_vet',
      name: 'QC Veterinary Department & Kapon',
      category: 'Kapon / LGU',
      address: 'Gate 2, Quezon City Hall Compound',
      lat: 14.65,
      lng: 121.05,
      xFraction: 0.56,
      yFraction: 0.28,
      details: 'Free anti-rabies vaccination & scheduled low-cost kapon drives for QC residents.',
    },
    {
      id: 'pin_paws',
      name: 'PAWS Animal Rehabilitation Center',
      category: 'Shelter',
      address: 'Aurora Blvd, Loyola Heights, QC',
      lat: 14.63,
      lng: 121.08,
      xFraction: 0.72,
      yFraction: 0.36,
      details: 'Verified partner shelter, adoption visits, and low-cost spay/neuter clinic.',
    },
    {
      id: 'pin_mnl_vib',
      name: 'Manila Vet Inspection Board',
      category: 'Kapon / LGU',
      address: 'Vitas, Tondo, Manila',
      lat: 14.62,
      lng: 120.96,
      xFraction: 0.28,
      yFraction: 0.44,
      details: 'LGU animal welfare coordination & rabies control unit.',
    },
    {
      id: 'pin_makati',
      name: 'Makati Vet Clinic & Adoption Desk',
      category: 'Vet Clinic',
      address: 'Brgy. Poblacion, Makati City',
      lat: 14.56,
      lng: 121.03,
      xFraction: 0.48,
      yFraction: 0.66,
      details: 'Emergency triage partner & weekday checkups for community rescues.',
    },
    {
      id: 'pin_pasig',
      name: 'Kapitolyo Rescue Hub & Pantry',
      category: 'Shelter',
      address: 'Brgy. Kapitolyo, Pasig City',
      lat: 14.57,
      lng: 121.06,
      xFraction: 0.65,
      yFraction: 0.6,
      details: '24/7 dry kibble pantry drop-off & foster transport staging point.',
    },
  ] as PartnerMapPin[],

  eduGuides: [
    {
      id: 'ra8485',
      tag: 'RA 8485 / RA 10631',
      titleEn: 'Philippine Animal Welfare Act',
      titleFil: 'Batas sa Kapakanan ng Hayop (RA 8485 / 10631)',
      bodyEn:
        'Amended by RA 10631, Philippine law strictly prohibits torture, neglect, dog meat trading, and abandonment. Violations carry fines up to ₱250,000 and imprisonment.',
      bodyFil:
        'Sa ilalim ng RA 8485 at RA 10631, mahigpit na ipinagbabawal ang pagmamaltrato, pagpapabaya, pagbebenta ng karne ng aso, at pag-abandona sa mga alagang hayop.',
    },
    {
      id: 'cruelty_report',
      tag: 'Cruelty Response',
      titleEn: 'How to Report Animal Cruelty Safely',
      titleFil: 'Tamang Proseso ng Pag-report ng Cruelty',
      bodyEn:
        '1) Ensure your personal safety first. 2) Document date, barangay, and clear photos/video without confronting suspects. 3) File with Barangay Officials, PNP Women & Children/Animal Desk, City Vet, or PAWS.',
      bodyFil:
        '1) Tiyakin muna ang sariling kaligtasan. 2) Kumuha ng malinaw na larawan, petsa, at barangay landmark. 3) I-report sa Barangay Hall, PNP Desk, City Vet Office, o PAWS.',
    },
    {
      id: 'first_aid',
      tag: 'First Aid',
      titleEn: 'Street First Aid for Injured Strays',
      titleFil: 'First Aid para sa Sugatang Stray',
      bodyEn:
        'Approach calmly from the side, use a clean towel or cardboard box for transport, keep wounds covered lightly, offer small sips of clean water, and never give human painkillers (like paracetamol/ibuprofen).',
      bodyFil:
        'Lumapit nang dahan-dahan, gumamit ng malinis na tuwalya o karton sa paglipat, magbigay ng kaunting tubig, at huwag kailanman magpainom ng gamot ng tao.',
    },
    {
      id: 'responsible_care',
      tag: 'Pet Care',
      titleEn: 'Responsible Aspin & Puspin Ownership',
      titleFil: 'Responsableng Pag-aalaga ng Aspin at Puspin',
      bodyEn:
        'Keep pets indoors or securely leashed, schedule annual anti-rabies vaccines under RA 9482 (Anti-Rabies Act), deworm regularly, and prioritize kapon (spay/neuter) to help reduce stray populations.',
      bodyFil:
        'Panatilihing ligtas sa loob ng bakuran, ipa-bakuna ng anti-rabies taon-taon (RA 9482), regular na deworming, at ipa-kapon upang maiwasan ang pagdami ng stray.',
    },
  ] as EduGuide[],

  quickChatReplies: [
    'Available pa po ba?',
    'On the way na po to location.',
    'Safe & rescued — heading to vet.',
    'Pwede po mag-schedule ng visit?',
  ],

  verificationStandards: [
    'SEC-registered animal welfare NGO or accredited LGU City Veterinary Office',
    'Valid Bureau of Animal Industry (BAI) Animal Welfare Facility registration',
    'Two community steward references & documented veterinary clinic partner',
    'Zero tolerance for cruelty media, scam donation drives, or false alerts',
  ],
};
