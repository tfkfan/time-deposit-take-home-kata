package org.ikigaidigital.bdd

import org.junit.platform.suite.api.ConfigurationParameter
import org.junit.platform.suite.api.IncludeEngines
import org.junit.platform.suite.api.SelectClasspathResource
import org.junit.platform.suite.api.Suite

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = "cucumber.glue", value = "org.ikigaidigital.bdd.external")
@ConfigurationParameter(key = "cucumber.object-factory", value = "io.cucumber.core.backend.DefaultObjectFactory")
@ConfigurationParameter(key = "cucumber.plugin", value = "pretty")
class CucumberExternalRunner
