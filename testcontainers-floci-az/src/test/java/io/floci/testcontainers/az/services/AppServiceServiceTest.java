package io.floci.testcontainers.az.services;

import io.floci.testcontainers.az.FlociAzContainer;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AppServiceServiceTest extends AbstractServiceTest {

    @Test
    void shouldRegisterSiteHostingAndKeepSiteStateWhenMocked() {
        RestResponse health = rest("GET", "/_floci/health", null);
        assertThat(health.isSuccessful()).as(health.toString()).isTrue();
        assertThat(health.json().path("services").path("appservice").asText()).isEqualTo("running");

        String site = createResourceGroup() + "/providers/Microsoft.Web/sites/mocksite?api-version=2023-12-01";
        RestResponse created = rest("PUT", site, """
                {"location":"eastus","kind":"app,linux,container",
                 "properties":{"siteConfig":{"linuxFxVersion":"DOCKER|nginx:alpine"}}}
                """);
        assertThat(created.isSuccessful()).as(created.toString()).isTrue();

        RestResponse fetched = rest("GET", site, null);
        assertThat(fetched.isSuccessful()).as(fetched.toString()).isTrue();
        assertThat(fetched.json().path("properties").path("defaultHostName").asText())
                .isEqualTo("mocksite.azurewebsites.net");
    }

    @Test
    void shouldDisableSiteHostingWhenOnlyArmIsEnabled() {
        try (FlociAzContainer armOnly = new FlociAzContainer(IMAGE)
                .disableAllServices()
                .withArmConfig(c -> c.enabled(true))) {
            armOnly.start();

            RestResponse health = rest(armOnly, "GET", "/_floci/health", null);
            assertThat(health.isSuccessful()).as(health.toString()).isTrue();
            assertThat(health.json().path("services").path("appservice").asText()).isEqualTo("available");
        }
    }
}
