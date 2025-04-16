package org.ontoenrich.export.rdf.lexicalAnalysis;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.UUID;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.vocabulary.RDFS;
import org.ontoenrich.core.Label;
import org.ontoenrich.core.LexicalEnvironment;
import org.ontoenrich.core.LexicalRegularity;
import org.ontoenrich.export.rdf.parameters.OntoEnrichUris;

import es.um.dis.tecnomod.oquo.dto.ConfigurationInfoDTO;

public class LA_RDFWrapper {
	
	private Model model = null;
	private ConfigurationInfoDTO laConfigurationInfoDto = null;
	private HashMap<LexicalRegularity, String> mapLRsToRdfURis = new HashMap<LexicalRegularity, String>();
	
	public LA_RDFWrapper ( LexicalEnvironment le, LinkedList<LexicalRegularity> lrs ) {
		
		// Create jena model to store the RDF
		model = ModelFactory.createDefaultModel();
		
		// Register the LRs
		for (LexicalRegularity lr : lrs) {

			// Create a random IRI for the LR
			String randomIRIString = OntoEnrichUris.namespaceString + "LR_" + UUID.randomUUID().toString();
			Resource lrResource = model.createResource(randomIRIString, model.createResource("https://purl.archive.org/oquo#LexicalRegularity"));
			model.add(lrResource, RDFS.label, lr.strPattern);
			
			// Add to the RDF the classes that exhibit the regularity
			for ( Label l : lr.idLabelsWhereItAppears ) {
				model.add(lrResource, model.createProperty("https://purl.archive.org/oquo#lexicalRegularityExhibitedBy"), model.createResource(l.getIdLabel()));
			}
			
			// Save the relation between the LR object and its URI
			mapLRsToRdfURis.put(lr, randomIRIString);
			
		}
		
		// Create the configuration of the LR
		laConfigurationInfoDto = new ConfigurationInfoDTO();
		String randomIRIString = OntoEnrichUris.namespaceString + "LaConfig_" + UUID.randomUUID().toString();
		laConfigurationInfoDto.setConfigurationIRI(randomIRIString);
		laConfigurationInfoDto.setSerializedConfiguration(le.getConfigExecutionContext());
						
	}
	
	// GETTERS AND SETTERS
		
	public Model getModel() {
		return model;
	}
	
	public ConfigurationInfoDTO getLaConfigurationInfoDto() {
		return laConfigurationInfoDto;
	}

	public HashMap<LexicalRegularity, String> getMapLRsToRdfURis() {
		return mapLRsToRdfURis;
	}
	
}
