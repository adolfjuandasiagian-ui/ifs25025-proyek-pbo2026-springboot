package com.cekdulu.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class VaadinStaticAssetCacheFilterTest {
    private final VaadinStaticAssetCacheFilter filter = new VaadinStaticAssetCacheFilter();

    @Test
    void cachesHashedBuildAssetsForOneYear() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest(
                "GET", "/VAADIN/build/generated-flow-imports-B-aQruVm.js");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) ->
                ((MockHttpServletResponse) res).setHeader("Cache-Control", "max-age=3600"));

        assertEquals("public, max-age=31536000, immutable", response.getHeader("Cache-Control"));
    }

    @Test
    void leavesNonHashedAssetsWithTheirExistingCachePolicy() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest(
                "GET", "/VAADIN/build/application.js");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) ->
                ((MockHttpServletResponse) res).setHeader("Cache-Control", "max-age=3600"));

        assertEquals("max-age=3600", response.getHeader("Cache-Control"));
    }
}
