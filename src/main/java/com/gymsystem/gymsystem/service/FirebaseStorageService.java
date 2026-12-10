package com.gymsystem.gymsystem.service;

import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class FirebaseStorageService {

    @Value("${firebase.bucket.name}")
    private String bucketName;

    @Value("${firebase.storage.path}")
    private String storagePath;

    private final ObjectProvider<Storage> storageProvider;

    private static final long MAX_BYTES = 5 * 1024 * 1024;
    private static final long MAX_PIXELES = 16000000;

    public String subirImagen(MultipartFile archivo,
            Integer idEmpresa) {

        if (archivo == null || archivo.isEmpty()) {
            return null;
        }

        if (archivo.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException(
                    "La imagen no puede superar los 5 MB");
        }

        byte[] contenido;
        String formato;

        try {
            contenido = archivo.getBytes();
            formato = validarImagen(contenido);

        } catch (IOException e) {
            throw new IllegalArgumentException(
                    "Seleccione una imagen JPG o PNG válida", e);
        }

        String extension = formato.equals("png") ? ".png" : ".jpg";
        String tipo = formato.equals("png") ? "image/png" : "image/jpeg";

        String ruta = storagePath
                + "/productos/"
                + idEmpresa
                + "/"
                + UUID.randomUUID()
                + extension;

        try {
            Storage storage = storageProvider.getObject();

            BlobId blobId = BlobId.of(bucketName, ruta);

            BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                    .setContentType(tipo)
                    .build();

            storage.create(blobInfo, contenido,
                    Storage.BlobTargetOption.doesNotExist());

            return ruta;

        } catch (RuntimeException e) {
            e.printStackTrace();
            throw new IllegalArgumentException(
                    "No fue posible guardar la imagen en Firebase", e);
        }
    }

    private String validarImagen(byte[] contenido) throws IOException {

        try (ImageInputStream entrada = ImageIO.createImageInputStream(
                new ByteArrayInputStream(contenido))) {

            if (entrada == null) {
                throw new IOException("Imagen inválida");
            }

            Iterator<ImageReader> lectores
                    = ImageIO.getImageReaders(entrada);

            if (!lectores.hasNext()) {
                throw new IOException("Formato inválido");
            }

            ImageReader lector = lectores.next();

            try {
                lector.setInput(entrada);

                String formato = lector.getFormatName()
                        .toLowerCase(Locale.ROOT);

                if (!formato.equals("jpeg")
                        && !formato.equals("png")) {
                    throw new IOException("Formato inválido");
                }

                if ((long) lector.getWidth(0)
                        * lector.getHeight(0) > MAX_PIXELES) {
                    throw new IllegalArgumentException(
                            "La imagen supera las dimensiones permitidas");
                }

                if (lector.read(0) == null) {
                    throw new IOException("Imagen inválida");
                }

                return formato;

            } finally {
                lector.dispose();
            }
        }
    }

    public Imagen obtenerImagen(String ruta, Integer idEmpresa) {

        String prefijo = storagePath
                + "/productos/"
                + idEmpresa
                + "/";

        if (ruta == null || !ruta.startsWith(prefijo)) {
            throw new IllegalArgumentException(
                    "Imagen no encontrada");
        }

        try {
            Storage storage = storageProvider.getObject();

            Blob blob = storage.get(
                    BlobId.of(bucketName, ruta));

            if (blob == null
                    || blob.getSize() > MAX_BYTES
                    || (!"image/png".equals(blob.getContentType())
                    && !"image/jpeg".equals(blob.getContentType()))) {

                throw new IllegalArgumentException(
                        "Imagen no encontrada");
            }

            return new Imagen(
                    blob.getContent(),
                    blob.getContentType());

        } catch (RuntimeException e) {

            throw new IllegalArgumentException(
                    "Imagen no encontrada", e);
        }
    }

    public record Imagen(byte[] contenido, String tipo) {
    }
}