/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package library;

/**
 *
 * @author Lorem Ipsum25
 */
public class autentikasi_exception extends Exception {

    public autentikasi_exception(String pesan) {
        super(pesan);
    }

    public autentikasi_exception(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
