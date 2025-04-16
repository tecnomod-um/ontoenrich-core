package org.ontoenrich.export.rdf.ontologyAnalysis;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

import org.ontoenrich.core.metrics.cpe.OWLClassCpeMetric_Result;

import es.um.dis.tecnomod.oquo.dto.ConfigurationInfoDTO;
import es.um.dis.tecnomod.oquo.dto.ObservationInfoDTO;
import es.um.dis.tecnomod.oquo.service.InstanceCreator;

public class OWLClass_CPE_Metric_RDFWrapper {
	
	public static void registerOwlClassCpeMetric_Result ( 
			OWLOntology_CPE_Metric_RDFWrapper owlOntologyCpeMetricWrapper, 
			OWLClassCpeMetric_Result owlClassCpeMetricResult ) {
		
		// Register the value of the metric as an observation
		ObservationInfoDTO observation = new ObservationInfoDTO();
			
		// Register the configuration of the CPE
		List<ConfigurationInfoDTO> configList = Arrays.asList(owlOntologyCpeMetricWrapper.getCpeConfigurationInfoDto());
		observation.setConfigurationDataList(configList);
				
		// Complete other fields of the observation
		observation.setSourceDocumentIRI(owlOntologyCpeMetricWrapper.getSourceOntology().getOntologyID().getOntologyIRI().get().toURI().toString());
		observation.setFeatureOfInterestIRI(owlClassCpeMetricResult.getSourceClass().getIRI().toURI().toString());
		observation.setFeatureOfInterestTypeIRI("owlclass");
		observation.setObservablePropertyIRI(null);
		observation.setMetricUsedIRI("https://purl.archive.org/oquo-ontoenrich#CpeMetric");
		observation.setScaleIRI("https://purl.archive.org/oquo-ontoenrich#CpeMetricRawScale");
		observation.setScaleTypeIRI("https://purl.archive.org/oquo#RawScale");
		observation.setRankingFunctionIRI("http://purl.org/net/QualityModel#HigherBest");
		observation.setInstrumentIRI(null);
		observation.setUnitOfMeasureIRI(null);
		observation.setValue(owlClassCpeMetricResult.getValue());
		observation.setTimestamp(Calendar.getInstance());

		// Register the observation in the model
		InstanceCreator.createObservation(owlOntologyCpeMetricWrapper.getModel(), observation);
						
	}
	
}
