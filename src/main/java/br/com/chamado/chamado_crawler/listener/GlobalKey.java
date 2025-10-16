package br.com.chamado.chamado_crawler.listener;

import br.com.chamado.chamado_crawler.model.Chamado;
import br.com.chamado.chamado_crawler.service.FileService;
import br.com.chamado.chamado_crawler.service.ScreenshotService;
import br.com.chamado.chamado_crawler.utils.TextCorrector;
import br.com.chamado.chamado_crawler.utils.Utils;
import org.jnativehook.GlobalScreen;
import org.jnativehook.keyboard.NativeKeyEvent;
import org.jnativehook.keyboard.NativeKeyListener;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@Component
public class GlobalKey implements NativeKeyListener {

    private final RestTemplate restTemplate = new RestTemplate();

    @Autowired
    private ScreenshotService screenshotService;

    @Autowired
    private FileService fileService;

    private boolean ctrlPressed = false;
    private boolean shiftPressed = false;
    private final Utils utils = new Utils();

    public GlobalKey() {
        try {

            Logger logger = Logger.getLogger(GlobalScreen.class.getPackage().getName());
            logger.setLevel(Level.WARNING);
            logger.setUseParentHandlers(false);

            GlobalScreen.registerNativeHook();
            GlobalScreen.addNativeKeyListener(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void nativeKeyPressed(NativeKeyEvent e) {
        switch (e.getKeyCode()) {
            case NativeKeyEvent.VC_CONTROL -> ctrlPressed = true;
            case NativeKeyEvent.VC_SHIFT -> shiftPressed = true;
            case NativeKeyEvent.VC_S -> {
                if (ctrlPressed && shiftPressed) {
                    triggerCapture();
                }
            }
        }
    }

    @Override
    public void nativeKeyReleased(NativeKeyEvent e) {
        switch (e.getKeyCode()) {
            case NativeKeyEvent.VC_CONTROL -> ctrlPressed = false;
            case NativeKeyEvent.VC_SHIFT -> shiftPressed = false;
        }
    }

    @Override
    public void nativeKeyTyped(NativeKeyEvent e) { }

    private void triggerCapture() {
        try {
            System.out.println("Atalho detectado! Capturando tela...");
            File imageFile = screenshotService.captureScreen();

            String ocrText = utils.readText(imageFile);

            Chamado chamado = utils.extractChamado(ocrText);

            chamado.setArquivoImagem(imageFile.getAbsolutePath());

            System.out.println("Captura concluída e salva!");

            System.out.println("Chamado antes de ir pro sendToAIAnalyzer(): " + chamado.getDescricao());
            System.out.println("Chamado antes de ir pro ocrText sendToAIAnalyzer(): " + ocrText.toString());

            sendToAIAnalyzer(chamado);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }


    private void sendToAIAnalyzer(Chamado chamado) {
        try {
            Map<String,Object> json = new HashMap<>();
            json.put("data", chamado.getData());
            json.put("titulo", chamado.getTitulo());
            json.put("descricao", chamado.getDescricao());
            json.put("areaImpactada", chamado.getAreaImpactada());
            json.put("solicitante", chamado.getSolicitante());
            json.put("prioridade", chamado.getPrioridade());
            json.put("tela", chamado.getTela());
            json.put("arquivoImagem", chamado.getArquivoImagem());

            Map<String,Object> respostaIA = restTemplate.postForObject(
                    "http://localhost:8081/analisar-os",
                    json,
                    Map.class
            );

            System.out.println("Resposta do AIAnalyzer: " + respostaIA);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
