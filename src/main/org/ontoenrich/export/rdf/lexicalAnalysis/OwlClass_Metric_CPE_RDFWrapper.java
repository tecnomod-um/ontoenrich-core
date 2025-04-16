package org.ontoenrich.export.rdf.lexicalAnalysis;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.UUID;

import org.apache.jena.vocabulary.OWL;
import org.ontoenrich.core.LexicalEnvironment;
import org.ontoenrich.core.metrics.cpe.OWLClassCpeMetric_Result;
import org.ontoenrich.export.rdf.parameters.OntoEnrichUris;
import org.semanticweb.owlapi.model.OWLOntology;

import es.um.dis.tecnomod.oquo.dto.ConfigurationInfoDTO;
import es.um.dis.tecnomod.oquo.dto.ObservationInfoDTO;
import es.um.dis.tecnomod.oquo.service.InstanceCreator;

public class OwlClass_Metric_CPE_RDFWrapper {
	
	public static void registerMetricResult ( LA_RDFWrapper laRDF, LexicalEnvironment le, OWLClassCpeMetric_Result metric ) {
		
		// Register the value of the metric as an observation
		ObservationInfoDTO observation = new ObservationInfoDTO();
		
		// Create the configuration of the Modularity
		ConfigurationInfoDTO modularityConfigurationInfoDto = new ConfigurationInfoDTO();
		String randomIRIString = OntoEnrichUris.namespaceString + "CpeConfig_" + UUID.randomUUID().toString();
		modularityConfigurationInfoDto.setConfigurationIRI(randomIRIString);
		modularityConfigurationInfoDto.setSerializedConfiguration(metric.getContext());
		
		// Register the configuration of the LA and the LR
		List<ConfigurationInfoDTO> configList = Arrays.asList(laRDF.getLaConfigurationInfoDto(), modularityConfigurationInfoDto);
		observation.setConfigurationDataList(configList);
		
		// Complete other fields of the observation
		if ( le.owlApiOntology.getOntologyID().getVersionIRI().isPresent() ) {
			observation.setSourceDocumentIRI(le.owlApiOntology.getOntologyID().getVersionIRI().get().toString());	
		}
		else {
			observation.setSourceDocumentIRI(le.owlApiOntology.getOntologyID().getOntologyIRI().toString());
		}
		observation.setFeatureOfInterestIRI(metric.getSourceClass().getIRI().toString());
		observation.setFeatureOfInterestTypeIRI(OWL.Class.getURI());
		observation.setObservablePropertyIRI(null);
		observation.setMetricUsedIRI("https://purl.archive.org/oquo-ontoenrich#CpeMetric");
		observation.setScaleIRI("https://purl.archive.org/oquo-ontoenrich#CpeMetricRawScale");
		observation.setScaleTypeIRI("https://purl.archive.org/oquo#RawScale");
		observation.setRankingFunctionIRI("http://purl.org/net/QualityModel#HigherBest");
		observation.setInstrumentIRI(null);
		observation.setUnitOfMeasureIRI(null);
		observation.setValue(metric.getValue());
		String result = metric.toString(le, le);
		observation.setDetails(Arrays.asList(result));
		observation.setTimestamp(Calendar.getInstance());

		// Register the observation in the model
		InstanceCreator.createObservation(laRDF.getModel(), observation);
		
	}

	
}
