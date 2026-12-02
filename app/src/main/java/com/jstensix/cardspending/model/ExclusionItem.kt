package com.jstensix.cardspending.model

/**
 * Fixed list of "실적 미인정" items. Each card picks the ones its issuer excludes.
 * Stored by enum name, so entries can be reordered or relabelled but never renamed.
 * Order is the chip order and also decides which item a payment is blamed on when several match,
 * so narrower items come before broader ones (SOCIAL_INSURANCE before INSURANCE).
 * Keywords avoid short words that hide inside everyday merchant names: no 자동차세 (자동차세차장),
 * no 수도세 (수도세탁), no 고등 (고등어), no bare 학교.
 */
enum class ExclusionItem(val label: String, val keywords: List<String>, val byInstallment: Boolean = false) {
    // 지자체세입금 is how Lotte names a local tax paid online.
    TAX(
        "세금·과태료",
        listOf("국세", "지방세", "세입금", "위택스", "홈택스", "이택스", "ETAX", "세무서", "세외수입", "과태료", "범칙금"),
    ),
    UTILITY("전기·가스·수도", listOf("한국전력", "한전", "전기요금", "도시가스", "상수도", "하수도", "수도요금")),
    SOCIAL_INSURANCE("4대보험", listOf("건강보험", "국민연금", "고용보험", "산재보험", "근로복지공단")),
    APARTMENT_FEE("아파트관리비", listOf("관리비", "관리사무소")),
    // No bare "렌트": it would also catch car rentals such as 쏘카/렌터카.
    RENT("월세·임대료", listOf("임대료", "월세", "부동산")),
    TUITION("학교 납입금·등록금", listOf("등록금", "납입금", "초등학교", "중학교", "고등학교", "대학교", "대학원")),
    CHILDCARE("보육료·유아학비", listOf("보육료", "육아학비", "유아학비")),
    GIFT_PREPAID("상품권·선불충전", listOf("상품권", "기프트카드", "선불")),
    // SKT bills only. SK브로드밴드 bills on its own and is not "SKT 통신요금" in card terms.
    SKT_TELECOM("SKT 통신요금", listOf("SKT", "SK텔레콤", "에스케이텔레콤")),
    INSURANCE("보험료", listOf("보험", "생명", "화재", "손해")),
    INSTALLMENT("할부 결제", emptyList(), byInstallment = true),
    ;

    fun matches(merchant: String, installment: Boolean): Boolean =
        if (byInstallment) installment else keywords.any { it in merchant }
}
