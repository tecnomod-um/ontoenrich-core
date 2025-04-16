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
		String randomIRIString = OntoEnrichUris.namespaceString + "ModularityConfig_" + UUID.randomUUID().toString();
		modularityConfigurationInfoDto.setConfigurationIRI(randomIRIString);
		modularityConfigurationInfoDto.setSerializedConfiguration(metric.getConfigExecutionContext());
		
		// Register the configuration of the LA and the LR
		List<ConfigurationInfoDTO> configList = Arrays.asList(laRDF.getLaConfigurationInfoDto(), modularityConfigurationInfoDto);
		observation.setConfigurationDataList(configList);
		
		// Complete other fields of the observation
		observation.setSourceDocumentIRI(metric.getLr().getSourceOntologyURI().toString());
		observation.setFeatureOfInterestIRI(laRDF.getMapLRsToRdfURis().get(metric.getLr()));
		observation.setFeatureOfInterestTypeIRI("https://purl.archive.org/oquo#LexicalRegularity");
		observation.setObservablePropertyIRI(null);
		observation.setMetricUsedIRI("https://purl.archive.org/oquo-ontoenrich#ModularityMetric");
		observation.setScaleIRI("https://purl.archive.org/oquo-ontoenrich#ModularityMetricRawScale");
		observation.setScaleTypeIRI("https://purl.archive.org/oquo#RawScale");
		observation.setRankingFunctionIRI("http://purl.org/net/QualityModel#HigherBest");
		observation.setInstrumentIRI(null);
		observation.setUnitOfMeasureIRI(null);
		observation.setValue(metric.getModularDistribution());
		//observation.setDetails("clase1: 20%, clase2: 40%");
		observation.setTimestamp(Calendar.getInstance());

		// Register the observation in the model
		InstanceCreator.createObservation(laRDF.getModel(), observation);
		
	}

	
}
