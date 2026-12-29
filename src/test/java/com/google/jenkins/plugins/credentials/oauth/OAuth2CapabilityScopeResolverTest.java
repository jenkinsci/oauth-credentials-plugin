package com.google.jenkins.plugins.credentials.oauth;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import edu.umd.cs.findbugs.annotations.NonNull;
import java.util.Collection;
import java.util.List;
import org.junit.Rule;
import org.junit.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.TestExtension;

public class OAuth2CapabilityScopeResolverTest {

    @Rule public JenkinsRule jenkins = new JenkinsRule();

    public interface TestCredentials extends OAuth2Credentials<TestRequirement> {}

    public interface OtherCredentials extends OAuth2Credentials<TestRequirement> {}

    public static class TestRequirement extends OAuth2ScopeRequirement {

        @Override
        public Collection<String> getScopes() {
            return List.of("test-scope");
        }
    }

    @TestExtension
    public static class NullResolver extends OAuth2CapabilityScopeResolver {

        @Override
        public boolean isApplicable(@NonNull Class<? extends OAuth2Credentials<?>> credentialsType) {
            return credentialsType == TestCredentials.class;
        }

        @Override
        public OAuth2ScopeRequirement resolveRequirement(
                @NonNull Collection<OAuth2ScopeCapability> capabilities) {
            return null;
        }
    }

    @TestExtension
    public static class SmtpResolver extends OAuth2CapabilityScopeResolver {

        @Override
        public boolean isApplicable(@NonNull Class<? extends OAuth2Credentials<?>> credentialsType) {
            return credentialsType == TestCredentials.class;
        }

        @Override
        public OAuth2ScopeRequirement resolveRequirement(
                @NonNull Collection<OAuth2ScopeCapability> capabilities) {
            if (capabilities.contains(OAuth2ScopeCapability.SMTP_AUTHENTICATE)) {
                return new TestRequirement();
            }
            return null;
        }
    }

    @Test
    public void continuesWhenApplicableResolverReturnsNull() {
        OAuth2ScopeRequirement requirement =
                OAuth2CapabilityScopeResolver.resolve(
                        TestCredentials.class, List.of(OAuth2ScopeCapability.SMTP_AUTHENTICATE));

        assertNotNull(requirement);
        assertEquals(List.of("test-scope"), requirement.getScopes());
    }

    @Test
    public void returnsNullWhenNoApplicableResolverSatisfiesCapabilities() {
        OAuth2ScopeRequirement requirement =
                OAuth2CapabilityScopeResolver.resolve(
                        TestCredentials.class, List.of(OAuth2ScopeCapability.of("UNSUPPORTED")));

        assertNull(requirement);
    }

    @Test
    public void returnsNullWhenNoResolverIsApplicable() {
        OAuth2ScopeRequirement requirement =
                OAuth2CapabilityScopeResolver.resolve(
                        OtherCredentials.class, List.of(OAuth2ScopeCapability.SMTP_AUTHENTICATE));

        assertNull(requirement);
    }
}
