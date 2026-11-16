package org.ontoenrich.export.rdf.ontologyAnalysis;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

import org.ontoenrich.core.metrics.cpe.OWLClassCpeMetric_Result;
import org.ontoenrich.export.rdf.parameters.OntoEnrichUris;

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
		observation.setFeatureOfInterestTypeIRI("http://www.w3.org/2002/07/owl#Class");
		observation.setMetricUsedIRI(OntoEnrichUris.OQUO_ONTOENRICH_NS + "CpeMetric");
		observation.setScaleIRI(OntoEnrichUris.OQUO_ONTOENRICH_NS + "CpeMetricRawScale");
		observation.setScaleTypeIRI("https://purl.org/oquo#RawScale");
		observation.setRankingFunctionIRI("http://purl.org/net/QualityModel#HigherBest");
		observation.setValue(owlClassCpeMetricResult.getValue());
		observation.setTimestamp(Calendar.getInstance());
		observation.setAgentIRI(OntoEnrichUris.ONTOENRICH_SOFTWARE_AGENT);
		observation.setAgentTypeIRI("http://www.w3.org/ns/prov#SoftwareAgent");

		// Register the observation in the model
		InstanceCreator.createObservation(owlOntologyCpeMetricWrapper.getModel(), observation);

	}

}
