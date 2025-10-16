package br.com.chamado.chamado_crawler.utils;

import br.com.chamado.chamado_crawler.model.Chamado;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.RescaleOp;
import java.io.File;
import java.sql.Timestamp;
import java.text.Normalizer;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class Utils {

    private final ITesseract tesseract;

    public Utils() {
        tesseract = new Tesseract();
        tesseract.setDatapath("src/main/resources/tessdata");
        tesseract.setLanguage("por");
        tesseract.setTessVariable("tessedit_char_whitelist",
                "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789:.,-()!?áéíóúãõâêçÁÉÍÓÚÃÕÂÊÇ@ ");
    }

    public String readText(File imageFile) throws Exception {
        BufferedImage img = ImageIO.read(imageFile);

        BufferedImage gray = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        Graphics g = gray.getGraphics();
        g.drawImage(img, 0, 0, null);
        g.dispose();

        RescaleOp rescale = new RescaleOp(1.5f, 0, null);
        rescale.filter(gray, gray);

        String text = tesseract.doOCR(gray);
        return preprocessOCR(text);
    }

    private String preprocessOCR(String text) {
        if (text == null || text.isBlank()) return "";

        text = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");

        text = text.replaceAll(":circulo_vermelho_preenchido:", " ")
                .replaceAll("[^\\p{L}\\p{N}\\p{P}\\p{Z}\\n]", " ");

        text = text.replaceAll("(?i)Descrevasuasolicitacao", "Descreva sua solicitacao")
                .replaceAll("(?i)FTImpactada\\??", "FT Impactada?")
                .replaceAll("(?i)NomeDaTelaouRotinadoSankhya", "Nome da Tela ou Rotina do Sankhya")
                .replaceAll("(?i)Prioriza[cç][aã]o", "Priorizacao")
                .replaceAll("(?i)Solicitante", "Solicitante");

        text = text.replaceAll("\\s+", " ").trim();

        return text;
    }

    public Chamado extractChamado(String ocrText) {
        Chamado chamado = new Chamado();

        LocalDate data = Instant.ofEpochMilli(System.currentTimeMillis())
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        chamado.setData(data.format(formatter));

        chamado.setTitulo(regexExtrair(ocrText, "(?i)titulo[:\\s]*([\\s\\S]*?)(?=Descreva sua solicitacao)"));
        chamado.setDescricao(regexExtrair(ocrText, "(?i)Descreva sua solicitacao[:\\s]*([\\s\\S]*?)(?=FT Impactada\\?)"));
        chamado.setAreaImpactada(regexExtrair(ocrText, "(?i)FT Impactada\\??[:\\s]*([\\s\\S]*?)(?=Nome da Tela ou Rotina do Sankhya)"));
        chamado.setTela(regexExtrair(ocrText, "(?i)Nome da Tela ou Rotina do Sankhya[:\\s]*([\\s\\S]*?)(?=Priorizacao)"));
        chamado.setPrioridade(regexExtrair(ocrText, "(?i)Priorizacao[:\\s]*([\\s\\S]*?)(?=Solicitante)"));
        String solicitante = regexExtrair(ocrText, "(?i)Solicitante[:\\s]*([\\s\\S]*$)");
        chamado.setSolicitante(solicitante.replaceAll("@", "").trim());

        return chamado;
    }

    private String regexExtrair(String texto, String regex) {
        if (texto == null || texto.isBlank()) return "";

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(texto);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return "";
    }

}
