package org.ontoenrich.export.rdf.lexicalAnalysis;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.UUID;

import org.ontoenrich.core.metrics.modularity.LrModularityMetric_Result;
import org.ontoenrich.export.rdf.parameters.OntoEnrichUris;

import es.um.dis.tecnomod.oquo.dto.ConfigurationInfoDTO;
import es.um.dis.tecnomod.oquo.dto.ObservationInfoDTO;
import es.um.dis.tecnomod.oquo.service.InstanceCreator;

public class LR_Metric_Modularity_RDFWrapper {

	public static void registerMetricResult ( LA_RDFWrapper laRDF, LrModularityMetric_Result metric ) {

		// Register the value of the metric as an observation
		ObservationInfoDTO observation = new ObservationInfoDTO();

		// Create the configuration of the Modularity
		ConfigurationInfoDTO modularityConfigurationInfoDto = new ConfigurationInfoDTO();
		String randomIRIString = OntoEnrichUris.OQUO_ONTOENRICH_NS + "ModularityConfig_" + UUID.randomUUID().toString();
		modularityConfigurationInfoDto.setConfigurationIRI(randomIRIString);
		modularityConfigurationInfoDto.setSerializedConfiguration(metric.getConfigExecutionContext());

		// Register the configuration of the LA and the LR
		List<ConfigurationInfoDTO> configList = Arrays.asList(laRDF.getLaConfigurationInfoDto(), modularityConfigurationInfoDto);
		observation.setConfigurationDataList(configList);

		// Complete other fields of the observation
		observation.setSourceDocumentIRI(metric.getLr().getSourceOntologyURI().toString());
		observation.setFeatureOfInterestIRI(laRDF.getMapLRsToRdfURis().get(metric.getLr()));
		observation.setFeatureOfInterestTypeIRI(OntoEnrichUris.OQUO_ONTOENRICH_NS + "LexicalRegularity");
		observation.setMetricUsedIRI(OntoEnrichUris.OQUO_ONTOENRICH_NS + "ModularityMetric");
		observation.setScaleIRI(OntoEnrichUris.OQUO_ONTOENRICH_NS + "ModularityMetricRawScale");
		observation.setScaleTypeIRI("https://purl.org/oquo#RawScale");
		observation.setRankingFunctionIRI("http://purl.org/net/QualityModel#HigherBest");
		observation.setValue(metric.getModularDistribution());
		//observation.setDetails("clase1: 20%, clase2: 40%");
		observation.setTimestamp(Calendar.getInstance());
		observation.setAgentIRI(OntoEnrichUris.ONTOENRICH_SOFTWARE_AGENT);
		observation.setAgentTypeIRI("http://www.w3.org/ns/prov#SoftwareAgent");

		// Register the observation in the model
		InstanceCreator.createObservation(laRDF.getModel(), observation);

	}


}
