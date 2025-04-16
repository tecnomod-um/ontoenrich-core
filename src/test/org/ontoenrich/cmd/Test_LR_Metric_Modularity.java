package org.ontoenrich.cmd;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Set;

import org.junit.Test;
import org.ontoenrich.config.TypeOfDelimiterStrategy;
import org.ontoenrich.config.TypeOfFilters;
import org.ontoenrich.config.TypeOfTargetEntity;
import org.ontoenrich.core.LexicalRegularity;
import org.ontoenrich.core.metrics.locality.LrLocalityMetric_Result;
import org.ontoenrich.core.metrics.modularity.LrModularityMetric;
import org.ontoenrich.core.metrics.modularity.LrModularityMetric_Result;
import org.ontoenrich.export.rdf.lexicalAnalysis.LA_RDFWrapper;
import org.ontoenrich.export.rdf.lexicalAnalysis.LR_Metric_Modularity_RDFWrapper;
import org.ontoenrich.owlapiextension.GetOWLClass;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;

import es.um.dis.tecnomod.oquo.utils.Namespaces;

public class Test_LR_Metric_Modularity {

	@Test
	public void calculate_LexicalAnalysis_CmdHelp()
			throws OWLOntologyCreationException, FileNotFoundException, IOException, Exception {

		// Check help
		String[] args = new String[] { "--help" };
		OntoEnrich.main(args);

	}

	@Test
	public void calculate_ModularityMetric_ToRdf()
			throws OWLOntologyCreationException, FileNotFoundException, IOException, Exception {

		// Generate the output file
		File outputRdfFile = File.createTempFile("la_", ".rdf");
		outputRdfFile.delete();

		// Create the parameters
		String[] args = new String[] { "--ontology-path-or-url",
				Paths.get(Test_LexicalAnalysis.resourcePath, "SCTJULY20_label_modified_module.owl").toString(), "--type-of-target-entity",
				TypeOfTargetEntity.CLASS_RDF_LABELS.toString(), "--case-sensitive", "false",
				"--type-of-delimiter-strategy", TypeOfDelimiterStrategy.CHARACTER_TOKENS_DELIMITER_LIST.toString(),
				"--character-delimiter-list", "\" ;_;-;/;,\"", "--minimum-coverage-threshold", String.valueOf(5),
				"--type-of-filters-list", TypeOfFilters.REMOVE_LRS_THAT_ARE_NOT_LABELS.toString(), 
				"--calculate-metric-modularity", "true",
				"--calculate-metric-modularity-classes-of-interest", "http://snomed.info/id/64572001,http://snomed.info/id/726711005,http://snomed.info/id/105590001",
				"--rdf-output-file", outputRdfFile.getPath(), "--include-obsolete-entities", "false"};
		
		for (String arg : args) {
			System.out.print(arg+" ");
		}

		OntoEnrich.main(args);

		// Copy the objects in the variables
		for ( LrModularityMetric_Result lrsModularity : OntoEnrich.lrsModularities ) {
			System.out.println(lrsModularity.toString());
			System.out.println();
		}

		// Shoy output
		System.out.println("RDF generated in file: " + outputRdfFile.getPath());

	}


}
