package br.com.chamado.chamado_crawler.service;

import br.com.chamado.chamado_crawler.model.Chamado;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;


@Service
public class FileService {
    public static String LOGS = "Chamados/Logs";
    public final ObjectMapper mapper = new ObjectMapper();

    public void saveChamdo(Chamado chamado){

        try{
            File pasta = new File(LOGS);

            if (!pasta.exists()) pasta.mkdir();

            File jsonFile = new File(pasta, "chamado_" + System.currentTimeMillis() + ".json");

            mapper.writerWithDefaultPrettyPrinter().writeValue(jsonFile, chamado);
            System.out.println("Chamado salvo em: " + jsonFile.getAbsolutePath());

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
