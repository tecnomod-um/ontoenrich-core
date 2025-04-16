package org.ontoenrich.cmd;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.LinkedList;
import java.util.List;

import org.junit.Test;
import org.ontoenrich.config.TypeOfDelimiterStrategy;
import org.ontoenrich.config.TypeOfFilters;
import org.ontoenrich.config.TypeOfTargetEntity;
import org.ontoenrich.core.Label;
import org.ontoenrich.core.LexicalEnvironment;
import org.ontoenrich.core.LexicalRegularity;
import org.ontoenrich.issues.Issue;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;

public class Test_LexicalAnalysis {

	public static final String resourcePath = Paths.get("", "src", "test", "org", "ontoenrich", "cmd").toAbsolutePath().toString();

	LexicalEnvironment le = null;
	List<Issue> issues = null;
	LinkedList<LexicalRegularity> lrs = null;

	@Test
	public void calculate_LexicalAnalysis_CmdHelp()
			throws OWLOntologyCreationException, FileNotFoundException, IOException, Exception {

		// Check help
		String[] args = new String[] { "--help" };
		OntoEnrich.main(args);

	}

	@Test
	public void calculate_LexicalAnalysisToRdf()
			throws OWLOntologyCreationException, FileNotFoundException, IOException, Exception {

		// Generate the output file
		File outputRdfFile = File.createTempFile("la_", ".rdf");
		outputRdfFile.delete();

		// Input onlology: no repeated labels and local ontology
		String inputOntology = Paths.get(resourcePath, "SCTJULY20_label_modified_module.owl").toString();
		// Input onlology: repeated labels
		//String inputOntology = inputOntology = "http://purl.obolibrary.org/obo/cvdo.owl";
		
		// Create the parameters
		String[] args = new String[] { "--ontology-path-or-url",
				inputOntology, "--type-of-target-entity",
				TypeOfTargetEntity.CLASS_RDF_LABELS.toString(), "--case-sensitive", "false",
				"--type-of-delimiter-strategy", TypeOfDelimiterStrategy.CHARACTER_TOKENS_DELIMITER_LIST.toString(),
				"--character-delimiter-list", "\" ;_;-;/;,\"", "--minimum-coverage-threshold", String.valueOf(5),
				"--type-of-filters-list", TypeOfFilters.REMOVE_LRS_THAT_ARE_NOT_LABELS.toString(), "--rdf-output-file",
				outputRdfFile.getPath(), "--include-obsolete-entities", "false" };
		
		for (String arg : args) {
			System.out.print(arg+" ");
		}

		OntoEnrich.main(args);

		// Copy the objects in the variables
		le = OntoEnrich.le;
		issues = OntoEnrich.le.issues;
		lrs = OntoEnrich.lrs;
		
		// STEP 5: print issues if any
		System.out.println("ISSUES found:");
		for ( Issue issue : issues ) {
			System.out.println("\t" + issue.getMessage());
		}
		System.out.println();

		// STEP 6: print the lexical regularities
		for (LexicalRegularity lr : lrs) {
			System.out.println(lr);
			for (Label l : lr.getIdLabelsWhereItAppears()) {
				System.out.println("\t" + l.getStrLabel());
			}
			System.out.println();
		}

		// Show output
		System.out.println("RDF generated in file: " + outputRdfFile.getPath());

	}

}
