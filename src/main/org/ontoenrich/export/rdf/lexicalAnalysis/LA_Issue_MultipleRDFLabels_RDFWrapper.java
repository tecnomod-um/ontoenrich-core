package org.ontoenrich.export.rdf.lexicalAnalysis;

import java.util.Arrays;
import java.util.Calendar;

import org.apache.jena.vocabulary.OWL;
import org.ontoenrich.export.rdf.parameters.OntoEnrichUris;
import org.ontoenrich.issues.IssueMultipleLabels;
import org.semanticweb.owlapi.model.OWLOntology;

import es.um.dis.tecnomod.oquo.dto.IssueInfoDTO;
import es.um.dis.tecnomod.oquo.dto.ObservationInfoDTO;
import es.um.dis.tecnomod.oquo.service.InstanceCreator;

public class LA_Issue_MultipleRDFLabels_RDFWrapper {

	public static void registerIssue ( LA_RDFWrapper laRDF, OWLOntology owlOntology, IssueMultipleLabels issue ) {

		// Register the value of the metric as an observation
		ObservationInfoDTO observation = new ObservationInfoDTO();

		// Complete other fields of the observation
		if ( owlOntology.getOntologyID().getVersionIRI().isPresent() ) {
			observation.setSourceDocumentIRI(owlOntology.getOntologyID().getVersionIRI().get().toString());
		}
		else {
			observation.setSourceDocumentIRI(owlOntology.getOntologyID().getOntologyIRI().toString());
		}
		observation.setFeatureOfInterestIRI(issue.getOwlClass().getIRI().toString());
		observation.setFeatureOfInterestTypeIRI(OWL.Class.getURI());
		observation.setMetricUsedIRI(OntoEnrichUris.OQUO_ONTOENRICH_NS + "LabelsByClassMetric");
		observation.setScaleIRI(OntoEnrichUris.OQUO_ONTOENRICH_NS + "LabelsByClassMetricRawScale");
		observation.setScaleTypeIRI("https://purl.org/oquo#RawScale");
		observation.setRankingFunctionIRI("http://purl.org/net/QualityModel#HigherBest");
		observation.setValue(issue.getNumOfLabels());
		observation.setTimestamp(Calendar.getInstance());
		observation.setAgentIRI(OntoEnrichUris.ONTOENRICH_SOFTWARE_AGENT);
		observation.setAgentTypeIRI("http://www.w3.org/ns/prov#SoftwareAgent");

		// Generate an issue
		IssueInfoDTO issueInfoDTO = new IssueInfoDTO();
		issueInfoDTO.setIssueType(OntoEnrichUris.OQUO_ONTOENRICH_NS + "MultipleLabelsIssue");
		issueInfoDTO.setMessage(issue.getMessage());
		issueInfoDTO.setHostAsset(issue.getOwlClass().getIRI().toString());
		observation.setIssues(Arrays.asList(issueInfoDTO));

		// Register the observation in the model
		InstanceCreator.createObservation(laRDF.getModel(), observation);

	}


}
