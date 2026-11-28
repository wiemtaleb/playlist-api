package com.demo.playlist_api.export;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;


class CsvExporterTest {

    private final CsvExporter exporter = new CsvExporter();

    @Test
    void escapesCommasAndQuotes() {
        String out = exporter.export(ExportFixtures.playlist());

        assertThat(out).startsWith("position,title,artist,album,genre,duration_seconds");
        assertThat(out).contains("1,\"Hello, World\",\"Les \"\"Alpha\"\"\",,\"Rock\",200");
        assertThat(out).contains("2,\"Deux\",\"Beta\",\"Album B\",\"Pop\",185");
    }
}