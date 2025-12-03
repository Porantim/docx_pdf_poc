package caixa.docx_pdf_poc.service;

import org.docx4j.Docx4J;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.slf4j.LoggerFactory;
import org.docx4j.convert.out.FOSettings;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;

import java.io.InputStream;
import java.io.OutputStream;

@Service
public class ConverterService {

    private static final Logger logger = LoggerFactory.getLogger(ConverterService.class);

    public void docxToPdf(InputStream docxInput, OutputStream pdfOutput) throws Exception {
        
        logger.info("Iniciando...");

        // carrega o docx
        WordprocessingMLPackage wordMLPackage = WordprocessingMLPackage.load(docxInput);
        logger.info("DOCX carregado");

        // configura FO (usa Apache FOP sob docx4j-export-fo)
        FOSettings foSettings = Docx4J.createFOSettings();
        foSettings.setOpcPackage(wordMLPackage);

        // gera PDF via FO para o OutputStream
        // FLAG_EXPORT_PREFER_XSL prefere XSL transformations estáveis
        Docx4J.toFO(foSettings, pdfOutput, Docx4J.FLAG_EXPORT_PREFER_XSL);

        pdfOutput.flush();
    }
}