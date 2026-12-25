package io.floci.testcontainers.az.config.services;

import io.floci.testcontainers.core.EnvironmentAliases;
import io.floci.testcontainers.core.config.services.AbstractServiceConfig;
import io.floci.testcontainers.core.config.services.AbstractServiceConfigBuilder;
import org.testcontainers.containers.Container;

import java.util.Optional;

/**
 * Configuration for Azure App Service site hosting in Floci Azure.
 *
 * <p>By default, sites keep their ARM state but their hostnames return HTTP 503 without starting
 * site containers. Disabling hosting leaves the Microsoft.Web ARM API available.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * AppServiceConfig config = AppServiceConfig.builder()
 *     .mocked(false)
 *     .startTimeoutSeconds(90)
 *     .requestTimeoutSeconds(30)
 *     .codePath("/app/data/appservice")
 *     .build();
 * }</pre>
 */
public class AppServiceConfig extends AbstractServiceConfig<AppServiceConfig.Builder> {

    private static final boolean DEFAULT_MOCKED = true;
    private static final int DEFAULT_START_TIMEOUT_SECONDS = 60;
    private static final int DEFAULT_REQUEST_TIMEOUT_SECONDS = 230;

    private final boolean mocked;
    private final int startTimeoutSeconds;
    private final int requestTimeoutSeconds;
    private final String codePath;

    private AppServiceConfig(Builder builder) {
        super(builder);
        this.mocked = builder.mocked;
        this.startTimeoutSeconds = builder.startTimeoutSeconds;
        this.requestTimeoutSeconds = builder.requestTimeoutSeconds;
        this.codePath = builder.codePath;
    }

    /**
     * Returns a new {@link Builder} for this configuration.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns a new {@link Builder} initialized with this configuration's values.
     *
     * @return a pre-populated builder
     */
    @Override
    public Builder toBuilder() {
        return new Builder(this);
    }

    /**
     * Returns whether App Service keeps ARM state without starting site containers.
     *
     * @return {@code true} if the service is mocked
     */
    public boolean isMocked() {
        return mocked;
    }

    /**
     * Returns how long Floci waits for a started site container to accept TCP connections.
     *
     * @return the startup timeout in seconds
     */
    public int getStartTimeoutSeconds() {
        return startTimeoutSeconds;
    }

    /**
     * Returns the timeout for requests proxied to a site container.
     *
     * @return the request timeout in seconds
     */
    public int getRequestTimeoutSeconds() {
        return requestTimeoutSeconds;
    }

    /**
     * Returns the directory inside the Floci container for packages deployed through Kudu.
     *
     * @return the package directory, or {@link Optional#empty()} to use Floci's default
     */
    public Optional<String> getCodePath() {
        return Optional.ofNullable(codePath);
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        boolean enabled = isEnabled();
        container.withEnv("FLOCI_AZ_SERVICES_APP_SERVICE_ENABLED", String.valueOf(enabled));

        // Null removes settings from an earlier configuration when hosting is disabled or the path is cleared.
        EnvironmentAliases.apply(container, "FLOCI_AZ_SERVICES_APP_SERVICE_MOCKED", enabled ? String.valueOf(mocked) : null);
        EnvironmentAliases.apply(container, "FLOCI_AZ_SERVICES_APP_SERVICE_START_TIMEOUT_SECONDS",
                enabled ? String.valueOf(startTimeoutSeconds) : null);
        EnvironmentAliases.apply(container, "FLOCI_AZ_SERVICES_APP_SERVICE_REQUEST_TIMEOUT_SECONDS",
                enabled ? String.valueOf(requestTimeoutSeconds) : null);
        EnvironmentAliases.apply(container, "FLOCI_AZ_SERVICES_APP_SERVICE_CODE_PATH", enabled ? codePath : null);
    }

    @Override
    public boolean requiresDockerSocket() {
        return isEnabled() && !mocked;
    }

    /**
     * Builder for {@link AppServiceConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, AppServiceConfig> {

        private boolean mocked = DEFAULT_MOCKED;
        private int startTimeoutSeconds = DEFAULT_START_TIMEOUT_SECONDS;
        private int requestTimeoutSeconds = DEFAULT_REQUEST_TIMEOUT_SECONDS;
        private String codePath;

        private Builder() {
            // Allow instantiation only via AppServiceConfig.builder()
        }

        /**
         * Creates a builder initialized with the values of the given {@link AppServiceConfig}.
         *
         * @param instance the configuration to copy
         */
        private Builder(AppServiceConfig instance) {
            super(instance);
            this.mocked = instance.mocked;
            this.startTimeoutSeconds = instance.startTimeoutSeconds;
            this.requestTimeoutSeconds = instance.requestTimeoutSeconds;
            this.codePath = instance.codePath;
        }

        /**
         * Sets whether to keep ARM state without starting site containers.
         *
         * @param mocked {@code true} to mock site hosting without Docker (default {@value DEFAULT_MOCKED})
         * @return this builder
         */
        public Builder mocked(boolean mocked) {
            this.mocked = mocked;
            return this;
        }

        /**
         * Sets how long Floci waits for a started site container to accept TCP connections.
         *
         * @param startTimeoutSeconds the startup timeout in seconds (default {@value DEFAULT_START_TIMEOUT_SECONDS})
         * @return this builder
         */
        public Builder startTimeoutSeconds(int startTimeoutSeconds) {
            this.startTimeoutSeconds = startTimeoutSeconds;
            return this;
        }

        /**
         * Sets the timeout for requests proxied to a site container.
         *
         * @param requestTimeoutSeconds the request timeout in seconds (default {@value DEFAULT_REQUEST_TIMEOUT_SECONDS})
         * @return this builder
         */
        public Builder requestTimeoutSeconds(int requestTimeoutSeconds) {
            this.requestTimeoutSeconds = requestTimeoutSeconds;
            return this;
        }

        /**
         * Sets the directory inside the Floci container for packages deployed through Kudu.
         * By default Floci uses {@code ${user.home}/.floci-az/appservice}.
         *
         * @param codePath the package directory ({@code null} to unset)
         * @return this builder
         */
        public Builder codePath(String codePath) {
            this.codePath = codePath;
            return this;
        }

        /**
         * Creates an immutable {@link AppServiceConfig} from this builder.
         *
         * @return the App Service configuration
         */
        @Override
        public AppServiceConfig build() {
            return new AppServiceConfig(this);
        }
    }
}
