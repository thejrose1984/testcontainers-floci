package io.floci.testcontainers.az.config.services;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static io.floci.testcontainers.core.testing.ContainerUtils.genericContainer;
import static org.assertj.core.api.Assertions.assertThat;

class AppServiceConfigTest {

    @Test
    void shouldApplyDefaultAppServiceConfig() {
        AppServiceConfig config = AppServiceConfig.builder().build();
        assertThat(config.isEnabled()).isTrue();
        assertThat(config.isMocked()).isTrue();
        assertThat(config.getStartTimeoutSeconds()).isEqualTo(60);
        assertThat(config.getRequestTimeoutSeconds()).isEqualTo(230);
        assertThat(config.getCodePath()).isEmpty();
    }

    @Test
    void shouldApplyCustomAppServiceConfig() {
        AppServiceConfig config = AppServiceConfig.builder()
                .enabled(false)
                .mocked(false)
                .startTimeoutSeconds(90)
                .requestTimeoutSeconds(30)
                .codePath("/app/data/appservice")
                .build();
        assertThat(config.isEnabled()).isFalse();
        assertThat(config.isMocked()).isFalse();
        assertThat(config.getStartTimeoutSeconds()).isEqualTo(90);
        assertThat(config.getRequestTimeoutSeconds()).isEqualTo(30);
        assertThat(config.getCodePath()).contains("/app/data/appservice");
    }

    @Test
    void shouldApplyDefaultEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        AppServiceConfig.builder().build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_AZ_SERVICES_APP_SERVICE_ENABLED", "true")
                .containsEntry("FLOCI_AZ_SERVICES_APP_SERVICE_MOCKED", "true")
                .containsEntry("FLOCI_AZ_SERVICES_APP_SERVICE_START_TIMEOUT_SECONDS", "60")
                .containsEntry("FLOCI_AZ_SERVICES_APP_SERVICE_REQUEST_TIMEOUT_SECONDS", "230")
                .doesNotContainKey("FLOCI_AZ_SERVICES_APP_SERVICE_CODE_PATH");
    }

    @Test
    void shouldApplyCustomEnvVarsToContainer() {
        GenericContainer<?> container = genericContainer();
        AppServiceConfig.builder()
                .mocked(false)
                .startTimeoutSeconds(90)
                .requestTimeoutSeconds(30)
                .codePath("/app/data/appservice")
                .build()
                .applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_AZ_SERVICES_APP_SERVICE_ENABLED", "true")
                .containsEntry("FLOCI_AZ_SERVICES_APP_SERVICE_MOCKED", "false")
                .containsEntry("FLOCI_AZ_SERVICES_APP_SERVICE_START_TIMEOUT_SECONDS", "90")
                .containsEntry("FLOCI_AZ_SERVICES_APP_SERVICE_REQUEST_TIMEOUT_SECONDS", "30")
                .containsEntry("FLOCI_AZ_SERVICES_APP_SERVICE_CODE_PATH", "/app/data/appservice");
    }

    @Test
    void shouldApplyDisabledEnvVarToContainer() {
        GenericContainer<?> container = genericContainer();
        AppServiceConfig config = AppServiceConfig.builder().codePath("/app/data/appservice").build();
        config.applyEnvVarsToContainer(container);
        config.toBuilder().enabled(false).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap())
                .containsEntry("FLOCI_AZ_SERVICES_APP_SERVICE_ENABLED", "false")
                .doesNotContainKey("FLOCI_AZ_SERVICES_APP_SERVICE_MOCKED")
                .doesNotContainKey("FLOCI_AZ_SERVICES_APP_SERVICE_START_TIMEOUT_SECONDS")
                .doesNotContainKey("FLOCI_AZ_SERVICES_APP_SERVICE_REQUEST_TIMEOUT_SECONDS")
                .doesNotContainKey("FLOCI_AZ_SERVICES_APP_SERVICE_CODE_PATH");
    }

    @Test
    void shouldPreserveValuesOnToBuilder() {
        AppServiceConfig config = AppServiceConfig.builder()
                .enabled(false)
                .mocked(false)
                .startTimeoutSeconds(90)
                .requestTimeoutSeconds(30)
                .codePath("/app/data/appservice")
                .build();
        AppServiceConfig copy = config.toBuilder().build();
        assertThat(copy.isEnabled()).isFalse();
        assertThat(copy.isMocked()).isFalse();
        assertThat(copy.getStartTimeoutSeconds()).isEqualTo(90);
        assertThat(copy.getRequestTimeoutSeconds()).isEqualTo(30);
        assertThat(copy.getCodePath()).contains("/app/data/appservice");
    }

    @Test
    void shouldRemoveCodePathWhenCleared() {
        GenericContainer<?> container = genericContainer();
        AppServiceConfig config = AppServiceConfig.builder().codePath("/app/data/appservice").build();
        config.applyEnvVarsToContainer(container);
        config.toBuilder().codePath(null).build().applyEnvVarsToContainer(container);

        assertThat(container.getEnvMap()).doesNotContainKey("FLOCI_AZ_SERVICES_APP_SERVICE_CODE_PATH");
    }

    @Test
    void shouldRequireDockerSocketWhileEnabledAndNotMocked() {
        assertThat(AppServiceConfig.builder().mocked(false).build().requiresDockerSocket()).isTrue();
        assertThat(AppServiceConfig.builder().mocked(true).build().requiresDockerSocket()).isFalse();
        assertThat(AppServiceConfig.builder().enabled(false).mocked(false).build().requiresDockerSocket()).isFalse();
    }
}
