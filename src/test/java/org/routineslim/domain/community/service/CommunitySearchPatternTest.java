package org.routineslim.domain.community.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** [커뮤니티 검색 - 권기쁨] 검색어 → LIKE 패턴 */
class CommunitySearchPatternTest {

    @Test
    void 소문자로_바꾸고_앞뒤에_퍼센트를_붙인다() {
        assertEquals("%netflix 파티%", CommunityServiceImpl.likePattern("Netflix 파티"));
    }

    @Test
    void LIKE_특수문자는_글자_그대로_찾는다() {
        assertEquals("%100\\%%", CommunityServiceImpl.likePattern("100%"));
        assertEquals("%a\\_b%", CommunityServiceImpl.likePattern("a_b"));
        assertEquals("%c\\\\d%", CommunityServiceImpl.likePattern("c\\d"));
    }
}
