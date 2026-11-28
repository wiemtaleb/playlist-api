package com.demo.playlist_api.export;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class JsonExporterTest {

    @Test
    void producesAJsonDocumentWithAllTracks() {
        JsonExporter exporter = new JsonExporter(JsonMapper.builder().build());   // import tools.jackson.databind.json.JsonMapper

        String out = exporter.export(ExportFixtures.playlist());

        assertThat(out).contains("Road trip").contains("Hello, World").contains("Beta");
        assertThat(out).contains("\"trackCount\"").contains("385");   // 200 + 185
    }
}