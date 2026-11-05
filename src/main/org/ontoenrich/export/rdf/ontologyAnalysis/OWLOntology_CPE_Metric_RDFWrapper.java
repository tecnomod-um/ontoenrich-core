package org.ontoenrich.export.rdf.ontologyAnalysis;

import java.util.List;
import java.util.UUID;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.ontoenrich.core.LexicalEnvironment;
import org.ontoenrich.export.rdf.parameters.OntoEnrichUris;
import org.semanticweb.owlapi.model.OWLOntology;

import es.um.dis.tecnomod.oquo.dto.ConfigurationInfoDTO;

public class OWLOntology_CPE_Metric_RDFWrapper {
	
	private Model model = null;
	private OWLOntology sourceOntology = null;
	private ConfigurationInfoDTO cpeConfigurationInfoDto = null;
	
	public OWLOntology_CPE_Metric_RDFWrapper ( OWLOntology sourceOntology, List<LexicalEnvironment> les ) {
		
		// Store the source ontology
		this.sourceOntology = sourceOntology;
		
		// Create jena model to store the RDF
		model = ModelFactory.createDefaultModel();
		
		// Create the configuration of the LR
		cpeConfigurationInfoDto = new ConfigurationInfoDTO();
		String randomIRIString = OntoEnrichUris.OQUO_ONTOENRICH_NS + "CpeConfig_" + UUID.randomUUID().toString();
		cpeConfigurationInfoDto.setConfigurationIRI(randomIRIString);
		String lesConfigString = ""; int count = 1;
		for ( LexicalEnvironment le : les ) {
			lesConfigString += "le"+count+"Config: "+le.getConfigExecutionContext();
			count++;
		}
		cpeConfigurationInfoDto.setSerializedConfiguration(lesConfigString);
						
	}
	
	// GETTERS AND SETTERS
		
	public Model getModel() {
		return model;
	}
	
	public OWLOntology getSourceOntology() {
		return sourceOntology;
	}
	
	public ConfigurationInfoDTO getCpeConfigurationInfoDto() {
		return cpeConfigurationInfoDto;
	}
	
}
