package cn.xuemz.utils;

import java.awt.image.BufferedImage;

/**
 * 翻转图片工具类
 *
 * @author xue_mz
 */
public class RotateImgUtil {

    /***
     * 顺时针旋转90度（通过交换图像的整数像素RGB 值）
     * @param bi
     * @return
     */
    public static BufferedImage rotateClockwise90(BufferedImage bi) {
        int width = bi.getWidth();
        int height = bi.getHeight();
        BufferedImage bufferedImage = new BufferedImage(height, width, bi.getType());
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (width >= height) {
                    bufferedImage.setRGB(j, i, bi.getRGB(i, j));
                } else {
                    bufferedImage.setRGB(height - 1 - j, width - 1 - i, bi.getRGB(i, j));
                }
            }
        }
        if (width >= height) {
            bufferedImage = rotateHorizon(bufferedImage);
        } else {
            bufferedImage = rotateVertical(bufferedImage);
        }
        return bufferedImage;
    }

    /***
     * 逆时针旋转90度/顺时针针旋转270度（通过交换图像的整数像素RGB 值）
     * @param bi
     * @return
     */
    public static BufferedImage rotateCounterclockwise90(BufferedImage bi) {
        int width = bi.getWidth();
        int height = bi.getHeight();
        BufferedImage bufferedImage = new BufferedImage(height, width, bi.getType());
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (width > height) {
                    bufferedImage.setRGB(height - 1 - j, width - 1 - i, bi.getRGB(i, j));
                } else {
                    bufferedImage.setRGB(j, i, bi.getRGB(i, j));
                }
            }
        }
        if (width > height) {
            bufferedImage = rotateHorizon(bufferedImage);
        } else {
            bufferedImage = rotateVertical(bufferedImage);
        }
        return bufferedImage;
    }

    /***
     * 旋转180度（通过交换图像的整数像素RGB 值）
     * @param bi
     * @return
     */
    public static BufferedImage rotate180(BufferedImage bi) {
        int width = bi.getWidth();
        int height = bi.getHeight();
        BufferedImage bufferedImage = new BufferedImage(width, height, bi.getType());
        for (int i = 0; i < width; i++)
            for (int j = 0; j < height; j++)
                bufferedImage.setRGB(width - i - 1, height - j - 1, bi.getRGB(i, j));
        return bufferedImage;
    }

    /***
     * 水平翻转
     * @param bi
     * @return
     */
    public static BufferedImage rotateHorizon(BufferedImage bi) {
        int width = bi.getWidth();
        int height = bi.getHeight();
        BufferedImage bufferedImage = new BufferedImage(width, height, bi.getType());
        for (int i = 0; i < width; i++)
            for (int j = 0; j < height; j++)
                bufferedImage.setRGB(width - i - 1, j, bi.getRGB(i, j));
        return bufferedImage;
    }

    /***
     * 垂直翻转
     * @param bi
     * @return
     */
    public static BufferedImage rotateVertical(BufferedImage bi) {
        int width = bi.getWidth();
        int height = bi.getHeight();
        BufferedImage bufferedImage = new BufferedImage(width, height, bi.getType());
        for (int i = 0; i < width; i++)
            for (int j = 0; j < height; j++)
                bufferedImage.setRGB(i, height - 1 - j, bi.getRGB(i, j));
        return bufferedImage;
    }
}
