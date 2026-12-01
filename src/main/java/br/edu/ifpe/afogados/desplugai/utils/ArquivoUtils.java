package br.edu.ifpe.afogados.desplugai.utils;


import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ArquivoUtils {

    private static final int MAX_IMAGENS = 5;
    private static final long MAX_TAMANHO_IMAGEM = 5 * 1024 * 1024;

    private static final Map<String, String> TIPOS_IMAGEM = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp"
    );

    public static void validarImagem(MultipartFile imagem) {

        if (imagem == null) {
            return;
        }

        if (imagem.getSize() > MAX_TAMANHO_IMAGEM) {
            throw new IllegalArgumentException(
                    "O feedback pode conter no máximo " + MAX_IMAGENS + " imagens."
            );
        }

        if (imagem.isEmpty()) {
            throw new IllegalArgumentException(
                    "A imagem recebida está vazia."
            );
        }

        if (imagem.getSize() > MAX_TAMANHO_IMAGEM) {
            throw new IllegalArgumentException(
                    "Cada imagem deve possuir no máximo 5 MB."
            );
        }

        try {

            byte[] bytes = imagem.getBytes();

            String mimeDetectado = detectarMimeType(bytes);

            if (mimeDetectado == null) {
                throw new IllegalArgumentException(
                        "Uma das imagens possui formato inválido ou não suportado."
                );
            }

            if (!mimeDetectado.equalsIgnoreCase(imagem.getContentType())) {
                throw new IllegalArgumentException(
                        "O tipo de conteúdo informado não corresponde ao conteúdo da imagem."
                );
            }

            validarExtensao(imagem.getOriginalFilename(), mimeDetectado);

        } catch (IOException e) {

            throw new IllegalArgumentException(
                    "Não foi possível ler uma das imagens recebidas.", e
            );
        }
    }

    public static String detectarMimeType(byte[] bytes) {

        if (bytes.length >= 3
                && (bytes[0] & 0xFF) == 0xFF
                && (bytes[1] & 0xFF) == 0xD8
                && (bytes[2] & 0xFF) == 0xFF) {

            return "image/jpeg";
        }

        if (bytes.length >= 8
                && (bytes[0] & 0xFF) == 0x89
                && bytes[1] == 0x50
                && bytes[2] == 0x4E
                && bytes[3] == 0x47
                && bytes[4] == 0x0D
                && bytes[5] == 0x0A
                && bytes[6] == 0x1A
                && bytes[7] == 0x0A) {

            return "image/png";
        }

        if (bytes.length >= 12
                && bytes[0] == 'R'
                && bytes[1] == 'I'
                && bytes[2] == 'F'
                && bytes[3] == 'F'
                && bytes[8] == 'W'
                && bytes[9] == 'E'
                && bytes[10] == 'B'
                && bytes[11] == 'P') {

            return "image/webp";
        }

        return null;
    }

    private static void validarExtensao(String nomeArquivo, String mimeType) {

        if (nomeArquivo == null || nomeArquivo.isBlank()) {
            throw new IllegalArgumentException(
                    "Uma das imagens não possui nome de arquivo."
            );
        }

        String extensao = nomeArquivo.substring(
                nomeArquivo.lastIndexOf('.') >= 0
                        ? nomeArquivo.lastIndexOf('.')
                        : nomeArquivo.length()
        ).toLowerCase(Locale.ROOT);

        String extensaoEsperada = TIPOS_IMAGEM.get(mimeType);

        if (extensaoEsperada == null || !extensao.equals(extensaoEsperada)) {
            throw new IllegalArgumentException(
                    "A extensão do arquivo não corresponde ao formato da imagem."
            );
        }
    }
}
