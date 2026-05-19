# Artistic Filters Application - Group 12

Java Swing image-processing project for Image Processing class.

## Group members
Berina, Olti, Rinesa, Alma

## Implemented features
- Load JPG, PNG, BMP images
- Show original and processed image panels
- Save processed image as PNG
- Grayscale conversion
- Brightness and contrast sliders
- Gaussian filter, Median filter, Sobel edge detection
- Histogram calculation and graphical display
- Histogram equalization
- Rotation 90 degrees and center crop
- Group 12 artistic filters: Cartoon effect, Sketch effect, Stylization

## Important note
The algorithms are implemented manually with pixel operations and convolution. The project does not use OpenCV ready-made functions such as pencilSketch or stylization.

## How to compile and run
From the project folder:

```bash
javac -d out src/main/java/com/group12/artisticfilters/*.java
java -cp out com.group12.artisticfilters.ArtisticFiltersApp
```

Requires Java JDK 8 or newer.
