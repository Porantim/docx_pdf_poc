package caixa.docx_pdf_poc;

import caixa.docx_pdf_poc.service.ConverterService;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ConverterServiceTest {

    private final ConverterService converterService = new ConverterService();

    @Test
    public void testDocxToPdf() throws Exception {
        // Cria um pacote DOCX válido em memória para o teste
        WordprocessingMLPackage wordMLPackage = WordprocessingMLPackage.createPackage();
        wordMLPackage.getMainDocumentPart().addStyledParagraphOfText("Title", "Hello, World!");

        // Salva o pacote em um array de bytes, que é um formato DOCX válido
        ByteArrayOutputStream docxOut = new ByteArrayOutputStream();
        wordMLPackage.save(docxOut);
        InputStream docxInput = new ByteArrayInputStream(docxOut.toByteArray());

        // Executa o serviço com o input válido
        ByteArrayOutputStream pdfOutput = new ByteArrayOutputStream();
        converterService.docxToPdf(docxInput, pdfOutput);

        assertNotNull(pdfOutput);
    }
}