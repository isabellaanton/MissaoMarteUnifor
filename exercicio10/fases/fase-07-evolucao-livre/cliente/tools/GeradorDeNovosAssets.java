import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import javax.imageio.ImageIO;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

/**
 * Gera so os assets novos da Fase 7, sem mexer nos originais:
 * as faixas de animação do inimigo e dos passageiros, a mesma arte para o perseguidor e sons/tiro.wav.
 * Uso, a partir da pasta cliente: java tools/GeradorDeNovosAssets.java
 */
public class GeradorDeNovosAssets {
    private static final float TAXA = 22050f;

    public static void main(String[] args) throws IOException {
        Path raiz = Paths.get(args.length > 0 ? args[0] : ".").resolve("core/assets");
        gerarFaixaDoInimigo(raiz.resolve("imagens"));
        gerarFaixaDePassageiro(raiz.resolve("imagens"));
        gerarPerseguidor(raiz.resolve("imagens"));
        gerarTiro(raiz.resolve("sons"));
        System.out.println("Assets novos gerados em " + raiz.toAbsolutePath().normalize());
    }

    // Duplica o sprite fornecido pela equipe para preservar o contrato animado de dois quadros.
    private static void gerarFaixaDoInimigo(Path pasta) throws IOException {
        BufferedImage origem = ImageIO.read(pasta.resolve("inimigo-isabela.png").toFile());
        BufferedImage faixa = new BufferedImage(origem.getWidth() * 2, origem.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < origem.getHeight(); y++) {
            for (int x = 0; x < origem.getWidth(); x++) {
                int pixel = origem.getRGB(x, y);
                faixa.setRGB(x, y, pixel);
                faixa.setRGB(x + origem.getWidth(), y, pixel);
            }
        }
        ImageIO.write(faixa, "png", pasta.resolve("inimigo-isabela-animado.png").toFile());
    }

    // Junta as três poses disponíveis da equipe em uma faixa para animar o passageiro astronauta.
    private static void gerarFaixaDePassageiro(Path pasta) throws IOException {
        String[] quadros = {
                "passageiro-astronauta-1-isabela.png",
                "passageiro-astronauta-2-isabela.png",
                "passageiro-astronauta-3-isabela.png"
        };
        BufferedImage primeiro = ImageIO.read(pasta.resolve(quadros[0]).toFile());
        BufferedImage faixa = new BufferedImage(primeiro.getWidth() * quadros.length, primeiro.getHeight(),
                BufferedImage.TYPE_INT_ARGB);
        for (int quadro = 0; quadro < quadros.length; quadro++) {
            BufferedImage imagem = quadro == 0 ? primeiro : ImageIO.read(pasta.resolve(quadros[quadro]).toFile());
            for (int y = 0; y < imagem.getHeight(); y++) {
                for (int x = 0; x < imagem.getWidth(); x++) {
                    faixa.setRGB(quadro * imagem.getWidth() + x, y, imagem.getRGB(x, y));
                }
            }
        }
        ImageIO.write(faixa, "png", pasta.resolve("passageiro-astronauta-isabela.png").toFile());
    }

    // Mantem o mesmo sprite; o comportamento de perseguidor e distinguido pelo movimento no jogo.
    private static void gerarPerseguidor(Path pasta) throws IOException {
        Files.copy(pasta.resolve("inimigo-isabela-animado.png"), pasta.resolve("perseguidor-isabela.png"),
                StandardCopyOption.REPLACE_EXISTING);
    }

    private static void gerarTiro(Path pasta) throws IOException {
        double duracao = 0.2;
        int amostras = (int) (TAXA * duracao);
        double[] buffer = new double[amostras];
        double fase = 0;
        for (int i = 0; i < amostras; i++) {
            double t = i / (double) amostras;
            double frequencia = 1500 - 1200 * t;
            fase += 2 * Math.PI * frequencia / TAXA;
            double onda = Math.signum(Math.sin(fase)) * 0.5 + Math.sin(fase) * 0.5;
            double ataque = Math.min(1, i / (0.003 * TAXA));
            double envelope = ataque * Math.exp(-4 * t);
            buffer[i] = onda * 0.35 * envelope;
        }
        byte[] bytes = new byte[amostras * 2];
        for (int i = 0; i < amostras; i++) {
            int valor = (int) Math.max(-32768, Math.min(32767, Math.round(buffer[i] * 32767)));
            bytes[2 * i] = (byte) (valor & 0xFF);
            bytes[2 * i + 1] = (byte) ((valor >> 8) & 0xFF);
        }
        AudioFormat formato = new AudioFormat(TAXA, 16, 1, true, false);
        try (AudioInputStream fluxo = new AudioInputStream(new ByteArrayInputStream(bytes), formato, amostras)) {
            AudioSystem.write(fluxo, AudioFileFormat.Type.WAVE, pasta.resolve("tiro.wav").toFile());
        }
    }
}
