/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Utils;

/**
 *
 * @author Lorem Ipsum25
 */
public class AutentikasiException extends Exception {

    public AutentikasiException(String pesan) {
        super(pesan);
    }

    public AutentikasiException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
