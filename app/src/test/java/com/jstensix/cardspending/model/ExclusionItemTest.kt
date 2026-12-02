package com.jstensix.cardspending.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExclusionItemTest {
    @Test fun keywordItems_matchMerchant() {
        assertTrue(ExclusionItem.TAX.matches("국세(카드납부)", false))
        assertTrue(ExclusionItem.UTILITY.matches("한국전력공사", false))
        assertFalse(ExclusionItem.INSURANCE.matches("세븐일레븐", false))
    }

    /** Real Lotte alert for a local tax paid online. */
    @Test fun taxItem_matchesLocalGovernmentRevenue() {
        assertTrue(ExclusionItem.TAX.matches("지자체세입금(온라인)", false))
        assertTrue(ExclusionItem.TAX.matches("서울시ETAX", false))
        assertTrue(ExclusionItem.TAX.matches("주정차위반 과태료", false))
    }

    @Test fun utilityItem_matchesWaterAndElectricity() {
        assertTrue(ExclusionItem.UTILITY.matches("성남시 상하수도사업소", false))
        assertTrue(ExclusionItem.UTILITY.matches("전기요금", false))
    }

    @Test fun socialInsurance_matchesPublicInsuranceOnly() {
        assertTrue(ExclusionItem.SOCIAL_INSURANCE.matches("국민건강보험공단", false))
        assertTrue(ExclusionItem.SOCIAL_INSURANCE.matches("국민연금공단", false))
        assertTrue(ExclusionItem.SOCIAL_INSURANCE.matches("근로복지공단(산재보험)", false))
        assertFalse(ExclusionItem.SOCIAL_INSURANCE.matches("한화손해보험(주)", false))
    }

    @Test fun tuitionItem_matchesSchools() {
        assertTrue(ExclusionItem.TUITION.matches("판교고등학교", false))
        assertTrue(ExclusionItem.TUITION.matches("OO대학원 등록금", false))
        assertFalse(ExclusionItem.TUITION.matches("달빛에구운고등어 (죽전점)", false))
    }

    @Test fun childcareItem_matchesSubsidizedFees() {
        assertTrue(ExclusionItem.CHILDCARE.matches("보육료", false))
        assertTrue(ExclusionItem.CHILDCARE.matches("유아학비 결제", false))
    }

    /** SKT bills only: SK브로드밴드 bills separately and is not the SKT telecom fee in card terms. */
    @Test fun sktItem_matchesSktBillOnly() {
        assertTrue(ExclusionItem.SKT_TELECOM.matches("SK텔레콤(자동납부)", false))
        assertTrue(ExclusionItem.SKT_TELECOM.matches("SKT통신요금", false))
        assertFalse(ExclusionItem.SKT_TELECOM.matches("SK브로드밴드-자동납", false))
    }

    @Test fun rentItem_matchesRentMerchants() {
        assertTrue(ExclusionItem.RENT.matches("월세 카드납부", false))
        assertTrue(ExclusionItem.RENT.matches("상가임대료", false))
        assertTrue(ExclusionItem.RENT.matches("행복부동산", false))
        assertFalse(ExclusionItem.RENT.matches("쏘카 렌트", false))
    }

    @Test fun installmentItem_matchesOnlyInstallment() {
        assertTrue(ExclusionItem.INSTALLMENT.matches("아무가게", true))
        assertFalse(ExclusionItem.INSTALLMENT.matches("아무가게", false))
    }

    /** Everyday merchants from real alerts must not trip any keyword item. */
    @Test fun everydayMerchants_matchNoItem() {
        val everyday = listOf(
            "세븐일레븐 판교LH테크노점", "스마일페이", "네이버페이", "(주)아름방송네트워크", "ANTHROPIC* CLAUDE SUB",
            "달빛에구운고등어 (죽전점)", "신세계 사우스시티 폴바셋(경기점7F)", "(주)다이소아성산업", "쿠팡(쿠페이)",
            "맥도날드동판교점", "Amazon_AWS_KCP", "(주)비바리퍼블리카", "(주)코리아세븐NewWave종각점",
        )
        everyday.forEach { merchant ->
            assertEquals(merchant, emptyList<ExclusionItem>(), ExclusionItem.entries.filter { it.matches(merchant, false) })
        }
    }
}
