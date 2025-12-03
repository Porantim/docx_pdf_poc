package caixa.docx_pdf_poc.controller;

import org.apache.tika.Tika;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import caixa.docx_pdf_poc.service.ConverterService;
import java.util.Set;

@RestController
@RequestMapping("/api/convert")
public class ConvertController {
    private final ConverterService convertService;
    private static final Logger logger = LoggerFactory.getLogger(ConvertController.class);
    private final Tika tika = new Tika();
    private static final Set<String> ALLOWED_DOCX_MIME_TYPES = Set.of(
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/zip",
        "application/x-tika-ooxml"
    );

  public ConvertController(ConverterService convertService) {
    this.convertService = convertService;
  }

@PostMapping(value = "/docx-to-pdf", consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE, produces = MediaType.APPLICATION_PDF_VALUE)
public ResponseEntity<byte[]> convertDocxToPdf(@RequestBody byte[] docxBytes) {

    try {
        String detectedType = tika.detect(docxBytes);
        if (!ALLOWED_DOCX_MIME_TYPES.contains(detectedType)) {
            logger.warn("Tipo de arquivo inválido recebido. Esperado um de: '{}', Recebido: '{}'", ALLOWED_DOCX_MIME_TYPES, detectedType);
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Tipo de arquivo inválido. Apenas DOCX é permitido.");
        }
    } catch (Exception e) {
        logger.error("Erro ao detectar o tipo do arquivo.", e);
        throw e;
    }

    // Usar try-with-resources garante que os streams sejam fechados automaticamente
    try (ByteArrayInputStream docxInput = new ByteArrayInputStream(docxBytes); ByteArrayOutputStream pdfOut = new ByteArrayOutputStream()) {

        convertService.docxToPdf(docxInput, pdfOut);
        byte[] pdfBytes = pdfOut.toByteArray();

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF) //   .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + outName + "\"")
            .body(pdfBytes);
            
    } catch (Exception e) {
        logger.error("Falha ao converter DOCX para PDF", e);
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erro durante a conversão do documento.", e);
    }
  }

}
