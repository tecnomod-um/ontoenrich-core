package org.ontoenrich.export.rdf.lexicalAnalysis;

import java.util.Arrays;
import java.util.Calendar;

import org.apache.jena.vocabulary.OWL;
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
		observation.setObservablePropertyIRI(null);
		observation.setMetricUsedIRI("https://purl.archive.org/oquo-ontoenrich#LabelsByClassMetric");
		observation.setScaleIRI("https://purl.archive.org/oquo-ontoenrich#LabelsByClassMetricRawScale");
		observation.setScaleTypeIRI("https://purl.archive.org/oquo#RawScale");
		observation.setRankingFunctionIRI("http://purl.org/net/QualityModel#HigherBest");
		observation.setInstrumentIRI(null);
		observation.setUnitOfMeasureIRI(null);
		observation.setValue(issue.getNumOfLabels());
		observation.setTimestamp(Calendar.getInstance());
		
		// Generate an issue
		IssueInfoDTO issueInfoDTO = new IssueInfoDTO();
		issueInfoDTO.setIssueType("https://purl.archive.org/oquo-ontoenrich#MultipleLabelsIssue");
		issueInfoDTO.setMessage(issue.getMessage());
		observation.setIssues(Arrays.asList(issueInfoDTO));
				
		// Register the observation in the model
		InstanceCreator.createObservation(laRDF.getModel(), observation);
		
	}

	
}
