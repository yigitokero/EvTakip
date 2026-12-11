package com.yigitokero.evtakip.domain

import com.yigitokero.evtakip.domain.TemplateDefinition
import com.yigitokero.evtakip.domain.TemplateSourceType
import com.yigitokero.evtakip.domain.model.DeviceCategory

/**
 * Bakım önerileri; üretici kullanım kılavuzlarındaki genel bakım bölümleri ve
 * yaygın güvenlik önerileri esas alınarak hazırlanmıştır. Kesin aralıklar cihaz
 * modeline göre değişebilir; kritik ve gazlı sistemlerde yetkili servis esastır.
 *
 * Bu dosyada uydurma kaynak bağlantısı bulunmaz. Kaynak türü, önerinin niteliğini
 * (üretici genel önerisi / güvenlik gerekliliği) ayırt etmek için kullanılır.
 */
object TemplateSeed {

    val all: List<TemplateDefinition> = listOf(
        TemplateDefinition(
            key = "kombi_yillik_bakim",
            deviceCategory = DeviceCategory.KOMBI.name,
            title = "Yıllık kombi bakımı",
            description = "Gazlı cihazlarda yıllık teknik bakım yetkili servis tarafından yapılmalıdır. " +
                "Genel öneri, bakımın yılda en az bir kez, ısıtma sezonu öncesinde yapılmasıdır. " +
                "Kullanıcı kendi başına gaz hattına veya yanma odasına müdahale etmemelidir.",
            recommendedMonths = listOf(9),
            recurrenceMonths = 12,
            requiresProfessional = true,
            sourceType = TemplateSourceType.SAFETY,
            sourceNote = "Yetkili servis gerekliliği ve yaygın yıllık bakım önerisi.",
        ),
        TemplateDefinition(
            key = "kombi_basinc_kontrol",
            deviceCategory = DeviceCategory.KOMBI.name,
            title = "Basınç ve görünür kontrol",
            description = "Basınç göstergesini kontrol edin, cihaz çevresinde su sızıntısı veya " +
                "anormal ses olup olmadığına bakın. Müdahale gereken durumlarda yetkili servisi arayın.",
            recommendedMonths = emptyList(),
            recurrenceMonths = 3,
            requiresProfessional = false,
            sourceType = TemplateSourceType.GENERAL,
            sourceNote = "Kullanıcı tarafından yapılabilecek güvenli görsel kontrol.",
        ),
        TemplateDefinition(
            key = "petek_sezon_kontrol",
            deviceCategory = DeviceCategory.PETEK.name,
            title = "Isıtma sezonu öncesi petek kontrolü",
            description = "Isıtma sezonu öncesinde peteklerin havasını alın ve görünür sızıntı, " +
                "soğuk bölge veya vana sorunlarını kontrol edin. Gerekiyorsa tesisat servisi çağırın.",
            recommendedMonths = listOf(9, 10),
            recurrenceMonths = 12,
            requiresProfessional = false,
            sourceType = TemplateSourceType.GENERAL,
            sourceNote = "Sezon öncesi genel ısıtma sistemi kontrolü.",
        ),
        TemplateDefinition(
            key = "petek_temizlik_degerlendirme",
            deviceCategory = DeviceCategory.PETEK.name,
            title = "Petek temizliği değerlendirmesi",
            description = "Isınma performansı düştüyse veya petek içinde birikim olduğu " +
                "düşünülüyorsa iç temizlik için uzman değerlendirmesi alın.",
            recommendedMonths = listOf(8, 9),
            recurrenceMonths = 24,
            requiresProfessional = true,
            sourceType = TemplateSourceType.GENERAL,
            sourceNote = "İç temizlik uzmanlık gerektirir; ihtiyaç durumunda değerlendirme.",
        ),
        TemplateDefinition(
            key = "sofben_yillik_bakim",
            deviceCategory = DeviceCategory.SOFBEN.name,
            title = "Yıllık şofben bakımı",
            description = "Gazlı şofbenlerde yanma, baca ve güvenlik kontrolleri yetkili servis " +
                "tarafından yıllık olarak yapılmalıdır. Kullanıcı kendi başına müdahale etmemelidir.",
            recommendedMonths = listOf(9),
            recurrenceMonths = 12,
            requiresProfessional = true,
            sourceType = TemplateSourceType.SAFETY,
            sourceNote = "Gazlı cihaz güvenliği; yetkili servis gerekliliği.",
        ),
        TemplateDefinition(
            key = "isitici_sezon_kontrol",
            deviceCategory = DeviceCategory.ELEKTRIKLI_ISITICI.name,
            title = "Sezon öncesi ısıtıcı kontrolü",
            description = "Toz birikimini temizleyin; kablo, fiş ve gövdede hasar olup olmadığını " +
                "kontrol edin. Hasar varsa cihazı kullanmayın.",
            recommendedMonths = listOf(10),
            recurrenceMonths = 12,
            requiresProfessional = false,
            sourceType = TemplateSourceType.GENERAL,
            sourceNote = "Elektrikli cihazlarda temel güvenlik kontrolü.",
        ),
        TemplateDefinition(
            key = "klima_filtre",
            deviceCategory = DeviceCategory.KLIMA.name,
            title = "Klima filtresi kontrolü ve temizliği",
            description = "Filtreleri kullanım yoğunluğuna göre 2-4 haftada bir kontrol edin; " +
                "toz birikmişse üretici kılavuzuna uygun şekilde temizleyin.",
            recommendedMonths = listOf(4, 5, 6, 7, 8, 9),
            recurrenceMonths = 1,
            requiresProfessional = false,
            sourceType = TemplateSourceType.MANUFACTURER,
            sourceNote = "Klima üreticilerinin kullanım kılavuzlarındaki filtre bakımı önerisi.",
        ),
        TemplateDefinition(
            key = "klima_sezon_kontrol",
            deviceCategory = DeviceCategory.KLIMA.name,
            title = "Sezon öncesi klima genel kontrolü",
            description = "Soğutma sezonu öncesinde genel kontrol, drenaj hattı ve gaz devresi " +
                "kontrolü için yetkili servis randevusu alınması önerilir.",
            recommendedMonths = listOf(4, 5),
            recurrenceMonths = 12,
            requiresProfessional = true,
            sourceType = TemplateSourceType.GENERAL,
            sourceNote = "Gaz devresi ve drenaj kontrolü servis gerektirir.",
        ),
        TemplateDefinition(
            key = "vantilator_sezon_temizlik",
            deviceCategory = DeviceCategory.VANTILATOR.name,
            title = "Sezon öncesi vantilatör temizliği",
            description = "Kanatlar ve motor çevresindeki tozu temizleyin; kablo ve düğmelerde " +
                "hasar olup olmadığını kontrol edin.",
            recommendedMonths = listOf(5),
            recurrenceMonths = 12,
            requiresProfessional = false,
            sourceType = TemplateSourceType.GENERAL,
            sourceNote = "Mevsim öncesi genel temizlik ve görsel kontrol.",
        ),
        TemplateDefinition(
            key = "buzdolabi_conta_havalandirma",
            deviceCategory = DeviceCategory.BUZDOLABI.name,
            title = "Kapı contası ve havalandırma kontrolü",
            description = "Kapı contalarının tam kapandığını kontrol edin; arka ve yan " +
                "havalandırma boşluklarının tozdan arındırıldığından emin olun.",
            recommendedMonths = listOf(1, 7),
            recurrenceMonths = 6,
            requiresProfessional = false,
            sourceType = TemplateSourceType.MANUFACTURER,
            sourceNote = "Buzdolabı kullanım kılavuzlarındaki bakım önerileri.",
        ),
        TemplateDefinition(
            key = "buzdolabi_genel_temizlik",
            deviceCategory = DeviceCategory.BUZDOLABI.name,
            title = "Buzdolabı genel temizliği",
            description = "Raftarı ve iç yüzeyleri uygun temizleyiciyle temizleyin; bozulmuş " +
                "gıdaları ayıklayın ve sıcaklık ayarını kontrol edin.",
            recommendedMonths = emptyList(),
            recurrenceMonths = 3,
            requiresProfessional = false,
            sourceType = TemplateSourceType.GENERAL,
            sourceNote = "Genel hijyen ve düzenli bakım önerisi.",
        ),
        TemplateDefinition(
            key = "bulasik_filtre",
            deviceCategory = DeviceCategory.BULASIK_MAKINESI.name,
            title = "Bulaşık makinesi filtre temizliği",
            description = "Tabandaki filtreyi çıkarıp kullanım kılavuzuna uygun şekilde temizleyin " +
                "ve yerine doğru oturduğundan emin olun.",
            recommendedMonths = emptyList(),
            recurrenceMonths = 1,
            requiresProfessional = false,
            sourceType = TemplateSourceType.MANUFACTURER,
            sourceNote = "Bulaşık makinesi kullanım kılavuzlarındaki filtre bakımı.",
        ),
        TemplateDefinition(
            key = "bulasik_puskurtme_temizlik",
            deviceCategory = DeviceCategory.BULASIK_MAKINESI.name,
            title = "Püskürtme kolları ve makine temizliği",
            description = "Püskürtme kollarının deliklerini kontrol edin; makine temizleyici " +
                "kullanarak kireç ve yağ birikimini azaltın.",
            recommendedMonths = emptyList(),
            recurrenceMonths = 3,
            requiresProfessional = false,
            sourceType = TemplateSourceType.GENERAL,
            sourceNote = "Periyodik temizlik ve kireç önleme önerisi.",
        ),
        TemplateDefinition(
            key = "camasir_filtre",
            deviceCategory = DeviceCategory.CAMASIR_MAKINESI.name,
            title = "Çamaşır makinesi filtre temizliği",
            description = "Alt kısımdaki pompa filtresini kullanım kılavuzuna uygun şekilde " +
                "temizleyin. Su tahliyesi sırasında zemini koruyun.",
            recommendedMonths = emptyList(),
            recurrenceMonths = 1,
            requiresProfessional = false,
            sourceType = TemplateSourceType.MANUFACTURER,
            sourceNote = "Çamaşır makinesi kullanım kılavuzlarındaki filtre bakımı.",
        ),
        TemplateDefinition(
            key = "camasir_cekmece_conta",
            deviceCategory = DeviceCategory.CAMASIR_MAKINESI.name,
            title = "Deterjan çekmecesi ve conta kontrolü",
            description = "Deterjan çekmecesini temizleyin; kapı contasında kir, yırtık veya " +
                "küf olup olmadığını kontrol edin.",
            recommendedMonths = emptyList(),
            recurrenceMonths = 1,
            requiresProfessional = false,
            sourceType = TemplateSourceType.GENERAL,
            sourceNote = "Koku ve küf oluşumunu önleyen düzenli temizlik.",
        ),
        TemplateDefinition(
            key = "kurutma_filtre",
            deviceCategory = DeviceCategory.KURUTMA_MAKINESI.name,
            title = "Kurutma makinesi filtre temizliği",
            description = "Tüy filtresini her kullanımdan sonra, yoğuşma ünitesi filtresini ise " +
                "üretici kılavuzundaki aralıkla temizleyin.",
            recommendedMonths = emptyList(),
            recurrenceMonths = 1,
            requiresProfessional = false,
            sourceType = TemplateSourceType.MANUFACTURER,
            sourceNote = "Kurutma makinesi kullanım kılavuzlarındaki filtre bakımı.",
        ),
        TemplateDefinition(
            key = "firin_genel_temizlik",
            deviceCategory = DeviceCategory.FIRIN.name,
            title = "Fırın genel temizliği",
            description = "İç yüzeyleri ve rafları uygun temizleyiciyle temizleyin; kapı contası " +
                "ve menteşelerde hasar olup olmadığını kontrol edin.",
            recommendedMonths = emptyList(),
            recurrenceMonths = 3,
            requiresProfessional = false,
            sourceType = TemplateSourceType.GENERAL,
            sourceNote = "Genel temizlik ve görsel kontrol önerisi.",
        ),
        TemplateDefinition(
            key = "ocak_genel_temizlik",
            deviceCategory = DeviceCategory.OCAK.name,
            title = "Ocak temizliği ve görünür kontrol",
            description = "Ocak yüzeyini ve bekleri temizleyin; gaz kokusu veya sarı alev gibi " +
                "durumlarda cihazı kullanmayı bırakıp yetkili servisi arayın.",
            recommendedMonths = emptyList(),
            recurrenceMonths = 1,
            requiresProfessional = false,
            sourceType = TemplateSourceType.GENERAL,
            sourceNote = "Düzenli temizlik; gaz kaçağı şüphesinde servis gereklidir.",
        ),
        TemplateDefinition(
            key = "ocak_gaz_baglanti",
            deviceCategory = DeviceCategory.OCAK.name,
            title = "Gaz bağlantısı güvenlik kontrolü",
            description = "Gazlı ocaklarda bağlantı ve sızdırmazlık kontrolü yetkili servis " +
                "tarafından yapılmalıdır. Gaz kokusu varsa vanayı kapatıp servisi arayın.",
            recommendedMonths = emptyList(),
            recurrenceMonths = 12,
            requiresProfessional = true,
            sourceType = TemplateSourceType.SAFETY,
            sourceNote = "Gazlı cihazlarda güvenlik kontrolü; yetkili servis gerekliliği.",
        ),
        TemplateDefinition(
            key = "mikrodalga_temizlik",
            deviceCategory = DeviceCategory.MIKRODALGA.name,
            title = "Mikrodalga iç temizliği",
            description = "İç yüzeyi ve döner tablayı temizleyin; kapı contası ve kilit " +
                "mekanizmasında hasar olup olmadığını kontrol edin.",
            recommendedMonths = emptyList(),
            recurrenceMonths = 1,
            requiresProfessional = false,
            sourceType = TemplateSourceType.GENERAL,
            sourceNote = "Hijyen ve kapak contası kontrolü.",
        ),
        TemplateDefinition(
            key = "supurge_filtre",
            deviceCategory = DeviceCategory.ELEKTRIKLI_SUPURGE.name,
            title = "Süpürge filtre ve hazne temizliği",
            description = "Toz haznesini boşaltın, filtreyi üretici kılavuzuna uygun şekilde " +
                "temizleyin veya değiştirin.",
            recommendedMonths = emptyList(),
            recurrenceMonths = 3,
            requiresProfessional = false,
            sourceType = TemplateSourceType.MANUFACTURER,
            sourceNote = "Elektrikli süpürge kullanım kılavuzlarındaki filtre bakımı.",
        ),
        TemplateDefinition(
            key = "robot_supurge_bakim",
            deviceCategory = DeviceCategory.ROBOT_SUPURGE.name,
            title = "Robot süpürge fırça ve filtre bakımı",
            description = "Ana ve yan fırçalardaki saç/tüy birikimini temizleyin, filtreyi " +
                "kontrol edin ve sensörleri yumuşak bezle silin.",
            recommendedMonths = emptyList(),
            recurrenceMonths = 1,
            requiresProfessional = false,
            sourceType = TemplateSourceType.MANUFACTURER,
            sourceNote = "Robot süpürge kullanım kılavuzlarındaki periyodik bakım.",
        ),
        TemplateDefinition(
            key = "su_aritma_filtre",
            deviceCategory = DeviceCategory.SU_ARITMA.name,
            title = "Su arıtma filtre değişimi",
            description = "Filtre ömrü cihaz modeline ve su kalitesine göre değişir. Üretici " +
                "kılavuzunda belirtilen filtre değişim aralığını esas alın.",
            recommendedMonths = emptyList(),
            recurrenceMonths = 6,
            requiresProfessional = true,
            sourceType = TemplateSourceType.MANUFACTURER,
            sourceNote = "Üretici filtre değişim aralığı; model bazında değişebilir.",
        ),
        TemplateDefinition(
            key = "diger_genel_kontrol",
            deviceCategory = DeviceCategory.DIGER.name,
            title = "Genel bakım ve güvenlik kontrolü",
            description = "Cihazın kullanım kılavuzundaki bakım bölümünü kontrol edin; kablo, " +
                "fiş ve görünür hasarları değerlendirin.",
            recommendedMonths = emptyList(),
            recurrenceMonths = 12,
            requiresProfessional = false,
            sourceType = TemplateSourceType.GENERAL,
            sourceNote = "Cihaza özel kılavuz esas alınmalıdır.",
        ),
    )

    fun forCategory(category: String): List<TemplateDefinition> =
        all.filter { it.deviceCategory == category }
}
