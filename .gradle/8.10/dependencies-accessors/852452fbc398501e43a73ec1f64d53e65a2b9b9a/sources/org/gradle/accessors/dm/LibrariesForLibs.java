package org.gradle.accessors.dm;

import org.gradle.api.NonNullApi;
import org.gradle.api.artifacts.MinimalExternalModuleDependency;
import org.gradle.plugin.use.PluginDependency;
import org.gradle.api.artifacts.ExternalModuleDependencyBundle;
import org.gradle.api.artifacts.MutableVersionConstraint;
import org.gradle.api.provider.Provider;
import org.gradle.api.model.ObjectFactory;
import org.gradle.api.provider.ProviderFactory;
import org.gradle.api.internal.catalog.AbstractExternalDependencyFactory;
import org.gradle.api.internal.catalog.DefaultVersionCatalog;
import java.util.Map;
import org.gradle.api.internal.attributes.ImmutableAttributesFactory;
import org.gradle.api.internal.artifacts.dsl.CapabilityNotationParser;
import javax.inject.Inject;

/**
 * A catalog of dependencies accessible via the {@code libs} extension.
 */
@NonNullApi
public class LibrariesForLibs extends AbstractExternalDependencyFactory {

    private final AbstractExternalDependencyFactory owner = this;
    private final MultitenancyLibraryAccessors laccForMultitenancyLibraryAccessors = new MultitenancyLibraryAccessors(owner);
    private final QuarkusLibraryAccessors laccForQuarkusLibraryAccessors = new QuarkusLibraryAccessors(owner);
    private final RestLibraryAccessors laccForRestLibraryAccessors = new RestLibraryAccessors(owner);
    private final VersionAccessors vaccForVersionAccessors = new VersionAccessors(providers, config);
    private final BundleAccessors baccForBundleAccessors = new BundleAccessors(objects, providers, config, attributesFactory, capabilityNotationParser);
    private final PluginAccessors paccForPluginAccessors = new PluginAccessors(providers, config);

    @Inject
    public LibrariesForLibs(DefaultVersionCatalog config, ProviderFactory providers, ObjectFactory objects, ImmutableAttributesFactory attributesFactory, CapabilityNotationParser capabilityNotationParser) {
        super(config, providers, objects, attributesFactory, capabilityNotationParser);
    }

    /**
     * Group of libraries at <b>multitenancy</b>
     */
    public MultitenancyLibraryAccessors getMultitenancy() {
        return laccForMultitenancyLibraryAccessors;
    }

    /**
     * Group of libraries at <b>quarkus</b>
     */
    public QuarkusLibraryAccessors getQuarkus() {
        return laccForQuarkusLibraryAccessors;
    }

    /**
     * Group of libraries at <b>rest</b>
     */
    public RestLibraryAccessors getRest() {
        return laccForRestLibraryAccessors;
    }

    /**
     * Group of versions at <b>versions</b>
     */
    public VersionAccessors getVersions() {
        return vaccForVersionAccessors;
    }

    /**
     * Group of bundles at <b>bundles</b>
     */
    public BundleAccessors getBundles() {
        return baccForBundleAccessors;
    }

    /**
     * Group of plugins at <b>plugins</b>
     */
    public PluginAccessors getPlugins() {
        return paccForPluginAccessors;
    }

    public static class MultitenancyLibraryAccessors extends SubDependencyFactory {

        public MultitenancyLibraryAccessors(AbstractExternalDependencyFactory owner) { super(owner); }

        /**
         * Dependency provider for <b>http</b> with <b>io.quarkiverse.multitenancy:quarkus-multitenancy-http</b> coordinates and
         * with version reference <b>multitenancy</b>
         * <p>
         * This dependency was declared in catalog libs.versions.toml
         */
        public Provider<MinimalExternalModuleDependency> getHttp() {
            return create("multitenancy.http");
        }

        /**
         * Dependency provider for <b>orm</b> with <b>io.quarkiverse.multitenancy:quarkus-multitenancy-orm</b> coordinates and
         * with version reference <b>multitenancy</b>
         * <p>
         * This dependency was declared in catalog libs.versions.toml
         */
        public Provider<MinimalExternalModuleDependency> getOrm() {
            return create("multitenancy.orm");
        }

    }

    public static class QuarkusLibraryAccessors extends SubDependencyFactory {
        private final QuarkusHibernateLibraryAccessors laccForQuarkusHibernateLibraryAccessors = new QuarkusHibernateLibraryAccessors(owner);
        private final QuarkusJdbcLibraryAccessors laccForQuarkusJdbcLibraryAccessors = new QuarkusJdbcLibraryAccessors(owner);
        private final QuarkusRestLibraryAccessors laccForQuarkusRestLibraryAccessors = new QuarkusRestLibraryAccessors(owner);

        public QuarkusLibraryAccessors(AbstractExternalDependencyFactory owner) { super(owner); }

        /**
         * Dependency provider for <b>bom</b> with <b>io.quarkus.platform:quarkus-bom</b> coordinates and
         * with version reference <b>quarkus</b>
         * <p>
         * This dependency was declared in catalog libs.versions.toml
         */
        public Provider<MinimalExternalModuleDependency> getBom() {
            return create("quarkus.bom");
        }

        /**
         * Dependency provider for <b>junit5</b> with <b>io.quarkus:quarkus-junit5</b> coordinates and
         * with <b>no version specified</b>
         * <p>
         * This dependency was declared in catalog libs.versions.toml
         */
        public Provider<MinimalExternalModuleDependency> getJunit5() {
            return create("quarkus.junit5");
        }

        /**
         * Group of libraries at <b>quarkus.hibernate</b>
         */
        public QuarkusHibernateLibraryAccessors getHibernate() {
            return laccForQuarkusHibernateLibraryAccessors;
        }

        /**
         * Group of libraries at <b>quarkus.jdbc</b>
         */
        public QuarkusJdbcLibraryAccessors getJdbc() {
            return laccForQuarkusJdbcLibraryAccessors;
        }

        /**
         * Group of libraries at <b>quarkus.rest</b>
         */
        public QuarkusRestLibraryAccessors getRest() {
            return laccForQuarkusRestLibraryAccessors;
        }

    }

    public static class QuarkusHibernateLibraryAccessors extends SubDependencyFactory {
        private final QuarkusHibernateOrmLibraryAccessors laccForQuarkusHibernateOrmLibraryAccessors = new QuarkusHibernateOrmLibraryAccessors(owner);

        public QuarkusHibernateLibraryAccessors(AbstractExternalDependencyFactory owner) { super(owner); }

        /**
         * Group of libraries at <b>quarkus.hibernate.orm</b>
         */
        public QuarkusHibernateOrmLibraryAccessors getOrm() {
            return laccForQuarkusHibernateOrmLibraryAccessors;
        }

    }

    public static class QuarkusHibernateOrmLibraryAccessors extends SubDependencyFactory {

        public QuarkusHibernateOrmLibraryAccessors(AbstractExternalDependencyFactory owner) { super(owner); }

        /**
         * Dependency provider for <b>panache</b> with <b>io.quarkus:quarkus-hibernate-orm-panache</b> coordinates and
         * with <b>no version specified</b>
         * <p>
         * This dependency was declared in catalog libs.versions.toml
         */
        public Provider<MinimalExternalModuleDependency> getPanache() {
            return create("quarkus.hibernate.orm.panache");
        }

    }

    public static class QuarkusJdbcLibraryAccessors extends SubDependencyFactory {

        public QuarkusJdbcLibraryAccessors(AbstractExternalDependencyFactory owner) { super(owner); }

        /**
         * Dependency provider for <b>h2</b> with <b>io.quarkus:quarkus-jdbc-h2</b> coordinates and
         * with <b>no version specified</b>
         * <p>
         * This dependency was declared in catalog libs.versions.toml
         */
        public Provider<MinimalExternalModuleDependency> getH2() {
            return create("quarkus.jdbc.h2");
        }

        /**
         * Dependency provider for <b>postgresql</b> with <b>io.quarkus:quarkus-jdbc-postgresql</b> coordinates and
         * with <b>no version specified</b>
         * <p>
         * This dependency was declared in catalog libs.versions.toml
         */
        public Provider<MinimalExternalModuleDependency> getPostgresql() {
            return create("quarkus.jdbc.postgresql");
        }

    }

    public static class QuarkusRestLibraryAccessors extends SubDependencyFactory {

        public QuarkusRestLibraryAccessors(AbstractExternalDependencyFactory owner) { super(owner); }

        /**
         * Dependency provider for <b>jackson</b> with <b>io.quarkus:quarkus-rest-jackson</b> coordinates and
         * with <b>no version specified</b>
         * <p>
         * This dependency was declared in catalog libs.versions.toml
         */
        public Provider<MinimalExternalModuleDependency> getJackson() {
            return create("quarkus.rest.jackson");
        }

    }

    public static class RestLibraryAccessors extends SubDependencyFactory {

        public RestLibraryAccessors(AbstractExternalDependencyFactory owner) { super(owner); }

        /**
         * Dependency provider for <b>assured</b> with <b>io.rest-assured:rest-assured</b> coordinates and
         * with <b>no version specified</b>
         * <p>
         * This dependency was declared in catalog libs.versions.toml
         */
        public Provider<MinimalExternalModuleDependency> getAssured() {
            return create("rest.assured");
        }

    }

    public static class VersionAccessors extends VersionFactory  {

        public VersionAccessors(ProviderFactory providers, DefaultVersionCatalog config) { super(providers, config); }

        /**
         * Version alias <b>multitenancy</b> with value <b>0.1.0</b>
         * <p>
         * If the version is a rich version and cannot be represented as a
         * single version string, an empty string is returned.
         * <p>
         * This version was declared in catalog libs.versions.toml
         */
        public Provider<String> getMultitenancy() { return getVersion("multitenancy"); }

        /**
         * Version alias <b>quarkus</b> with value <b>3.38.0</b>
         * <p>
         * If the version is a rich version and cannot be represented as a
         * single version string, an empty string is returned.
         * <p>
         * This version was declared in catalog libs.versions.toml
         */
        public Provider<String> getQuarkus() { return getVersion("quarkus"); }

    }

    public static class BundleAccessors extends BundleFactory {

        public BundleAccessors(ObjectFactory objects, ProviderFactory providers, DefaultVersionCatalog config, ImmutableAttributesFactory attributesFactory, CapabilityNotationParser capabilityNotationParser) { super(objects, providers, config, attributesFactory, capabilityNotationParser); }

    }

    public static class PluginAccessors extends PluginFactory {

        public PluginAccessors(ProviderFactory providers, DefaultVersionCatalog config) { super(providers, config); }

        /**
         * Plugin provider for <b>quarkus</b> with plugin id <b>io.quarkus</b> and
         * with version reference <b>quarkus</b>
         * <p>
         * This plugin was declared in catalog libs.versions.toml
         */
        public Provider<PluginDependency> getQuarkus() { return createPlugin("quarkus"); }

    }

}
