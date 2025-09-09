package com.figma.tohtml.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for FigmaColor using modern Java 17 testing features
 */
class FigmaColorTest {

    @Test
    void shouldCreateValidColor() {
        var color = new FigmaColor(0.5, 0.7, 0.9, 1.0);
        
        assertThat(color.r()).isEqualTo(0.5);
        assertThat(color.g()).isEqualTo(0.7);
        assertThat(color.b()).isEqualTo(0.9);
        assertThat(color.a()).isEqualTo(1.0);
    }

    @Test
    void shouldClampValuesToValidRange() {
        var color = new FigmaColor(-0.1, 1.5, 0.5, 2.0);
        
        assertThat(color.r()).isEqualTo(0.0);
        assertThat(color.g()).isEqualTo(1.0);
        assertThat(color.b()).isEqualTo(0.5);
        assertThat(color.a()).isEqualTo(1.0);
    }

    @ParameterizedTest
    @CsvSource({
        "1.0, 0.0, 0.0, 1.0, rgba(255, 0, 0, 1.000)",
        "0.0, 1.0, 0.0, 1.0, rgba(0, 255, 0, 1.000)",
        "0.0, 0.0, 1.0, 0.5, rgba(0, 0, 255, 0.500)",
        "0.5, 0.5, 0.5, 1.0, rgba(128, 128, 128, 1.000)"
    })
    void shouldConvertToCssRgba(double r, double g, double b, double a, String expected) {
        var color = new FigmaColor(r, g, b, a);
        assertThat(color.toCssRgba()).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
        "1.0, 0.0, 0.0, #ff0000",
        "0.0, 1.0, 0.0, #00ff00",
        "0.0, 0.0, 1.0, #0000ff",
        "0.5, 0.5, 0.5, #808080"
    })
    void shouldConvertToCssHex(double r, double g, double b, String expected) {
        var color = new FigmaColor(r, g, b, 1.0);
        assertThat(color.toCssHex()).isEqualTo(expected);
    }

    @Test
    void shouldCreateFromHexString() {
        var color1 = FigmaColor.fromHex("#ff0000");
        assertThat(color1.toCssHex()).isEqualTo("#ff0000");

        var color2 = FigmaColor.fromHex("00ff00");
        assertThat(color2.toCssHex()).isEqualTo("#00ff00");

        var color3 = FigmaColor.fromHex("#f00");
        assertThat(color3.toCssHex()).isEqualTo("#ff0000");
    }

    @Test
    void shouldCalculateLuminance() {
        var white = FigmaColor.WHITE;
        var black = FigmaColor.BLACK;
        
        assertThat(white.getLuminance()).isCloseTo(1.0, org.assertj.core.data.Offset.offset(0.01));
        assertThat(black.getLuminance()).isCloseTo(0.0, org.assertj.core.data.Offset.offset(0.01));
    }

    @Test
    void shouldCalculateContrastRatio() {
        var white = FigmaColor.WHITE;
        var black = FigmaColor.BLACK;
        
        var contrastRatio = white.getContrastRatio(black);
        assertThat(contrastRatio).isCloseTo(21.0, org.assertj.core.data.Offset.offset(0.1));
    }

    @Test
    void shouldDetectTransparency() {
        var transparent = FigmaColor.TRANSPARENT;
        var opaque = FigmaColor.WHITE;
        
        assertThat(transparent.isTransparent()).isTrue();
        assertThat(transparent.isOpaque()).isFalse();
        assertThat(opaque.isTransparent()).isFalse();
        assertThat(opaque.isOpaque()).isTrue();
    }
}
