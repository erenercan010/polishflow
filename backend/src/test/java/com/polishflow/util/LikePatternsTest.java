package com.polishflow.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LikePatternsTest {

    @Test
    void noSearchTextMatchesEverything() {
        assertThat(LikePatterns.contains(null)).isEqualTo("%");
        assertThat(LikePatterns.contains("   ")).isEqualTo("%");
    }

    @Test
    void trimsAndLowercasesTheText() {
        assertThat(LikePatterns.contains("  Chleb ")).isEqualTo("%chleb%");
    }

    @Test
    void escapesWildcardsSoTheyAreSearchedLiterally() {
        assertThat(LikePatterns.contains("100%_a\\b")).isEqualTo("%100\\%\\_a\\\\b%");
    }
}
