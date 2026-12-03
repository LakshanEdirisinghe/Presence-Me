package edu.lakshaned.presencemeapp;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

public class QrCodeGenerator {

    public static Bitmap generate(String qrToken) throws WriterException {

        QRCodeWriter writer = new QRCodeWriter();

        BitMatrix bitMatrix = writer.encode(
                qrToken,
                BarcodeFormat.QR_CODE,
                512,
                512
        );

        Bitmap bitmap = Bitmap.createBitmap(
                512,
                512,
                Bitmap.Config.RGB_565
        );

        for (int x = 0; x < 512; x++) {
            for (int y = 0; y < 512; y++) {

                bitmap.setPixel(
                        x,
                        y,
                        bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE
                );
            }
        }

        return bitmap;
    }
}