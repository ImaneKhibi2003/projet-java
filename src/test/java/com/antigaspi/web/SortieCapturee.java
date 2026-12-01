package com.antigaspi.web;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/** Flux de sortie de test : garde en mémoire ce que le servlet a écrit. */
public class SortieCapturee extends ServletOutputStream {

    private final ByteArrayOutputStream tampon = new ByteArrayOutputStream();

    @Override
    public boolean isReady() {
        return true;
    }

    @Override
    public void setWriteListener(WriteListener listener) {
        // inutile pour les tests
    }

    @Override
    public void write(int octet) {
        tampon.write(octet);
    }

    @Override
    public void write(byte[] octets, int debut, int longueur) {
        tampon.write(octets, debut, longueur);
    }

    public byte[] octets() {
        return tampon.toByteArray();
    }

    /** Le texte écrit, sans le BOM éventuel. */
    public String texte() {
        String texte = new String(octets(), StandardCharsets.UTF_8);
        return texte.startsWith("\uFEFF") ? texte.substring(1) : texte;
    }

    /** Les lignes du fichier (séparées par CRLF), en-tête compris. */
    public String[] lignes() {
        String texte = texte();
        return texte.isEmpty() ? new String[0] : texte.split("\r\n");
    }
}
