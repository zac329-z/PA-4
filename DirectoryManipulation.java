import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.nio.file.*;
import java.text.DecimalFormat;
import java.util.*;

/**
 * File Manipulation
 * Calculates the total size of directories and all their contents recursively
 */
public class DirectoryManipulation {
    
    private static final DecimalFormat SIZE_FORMAT = new DecimalFormat("#,##0.##");
    private DirectoryStatistics stats;
    
    /**
     * Calculate the total size of a directory recursively
     * @param directoryPath Path to the directory
     * @return Total size in bytes
     * @throws IllegalArgumentException if path is invalid
     * O(n)
     */
    public long calculateDirectorySize(String directoryPath) throws IllegalArgumentException,SecurityException{
        if(directoryPath.equals(null)){
            throw new IllegalArgumentException();
        }
        File directory = new File(directoryPath);
        return calculateDirectorySize(directory);
    }
    
    /**
     * Calculate the total size of a directory recursively
     * @param directory File object representing the directory
     * @return Total size in bytes
     * O(n)
     */
    public long calculateDirectorySize(File fileObject) throws IllegalArgumentException,SecurityException{
        validateDirectory(fileObject);
        stats = new DirectoryStatistics();
        return calculateDirectorySizeRecursive(fileObject);
    }
    
    /**
     * Recursive method to calculate directory size with detailed statistics
     * @param file Current file or directory being processed
     * @param depth Current recursion depth
     * @return Size of the current file/directory and all its contents
     * O(n)
     */
    private long calculateDirectorySizeRecursive(File fileObject) throws IllegalArgumentException{
        if (fileObject == null || !fileObject.exists()) {
            return 0;
        }

        if (fileObject instanceof File) {
            long fileSize = fileObject.length();
            stats.incrementFileCount();
            stats.addToTotalSize(fileSize);
            stats.updateLargestFile(fileSize, fileObject.getName());

            String extension = getFileExtension(fileObject.getName());
            stats.addExtensionSize(extension, fileSize);

            return fileSize;
        }
        else{
            stats.incrementDirectoryCount();
            File[] contents = fileObject.listFiles();
            long totalSize = 0;

            if (contents != null) {
                for (File item : contents) {
                    totalSize += calculateDirectorySizeRecursive(item);
                }
            }

            return totalSize;
        }

    }
    
    /**
     * Get detailed analysis of directory with statistics
     * @param directory name of the directory to analyze
     * @return DirectoryStatistics object with detailed information
     * O(n)
     */
    public DirectoryStatistics analyzeDirectory(String directory) {
        calculateDirectorySize(directory);
        return stats;
    }

    /**
     * Get detailed analysis of directory with statistics
     * @param directory File object to analyze
     * @return DirectoryStatistics object with detailed information
     * O(n)
     */
    private DirectoryStatistics analyzeDirectory(File directory) {
        calculateDirectorySize(directory);
        return stats;
    }
    
    /**
     * Validate that the given file is a valid directory
     * @param directory File to validate
     * O(1)
     */
    private void validateDirectory(File directory) {
        if(directory.equals(null)||!directory.exists()||!(directory instanceof File)){
            throw new IllegalArgumentException();
        }
        else if(!directory.canRead()){
            throw new SecurityException();
        }
    }
    
    /**
     * Get file extension from filename
     * @param fileName Name of the file
     * @return File extension (without dot) or "no extension"
     * O(k)
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf('.') == -1 || fileName.lastIndexOf('.') == 0 || fileName.endsWith(".")) {
            return "no extension";
        }

        return fileName.substring(fileName.lastIndexOf('.') + 1);
    }

    
    /**
     * Format bytes into human-readable format
     * @param bytes Number of bytes
     * @return Formatted string (e.g., "1.5 GB", "234.7 MB")
     * O(1)
     */
    public static String formatBytes(long bytes) {
        return SIZE_FORMAT.format(bytes) + "B";
    }
    
    /**
     * Print detailed directory analysis report
     * @param stats DirectoryStatistics object
     * @param directoryPath Original directory path
     * O(e^2_)
     */
    public void printDetailedReport(DirectoryStatistics stats, String directoryPath) {
        System.out.println("═══════════════════════════════════════");
        System.out.println("    Directory Analysis Results");
        System.out.println("═══════════════════════════════════════");
        System.out.println("Directory: " + directoryPath);
        System.out.println("Analysis Date: " + new Date());
        System.out.println();
        
        System.out.println("SUMMARY:");
        System.out.println("--------");
        System.out.println("Total Size: " + formatBytes(stats.getTotalSize()) + " (" + SIZE_FORMAT.format(stats.getTotalSize()) + " bytes)");
        System.out.println("Files: " + SIZE_FORMAT.format(stats.getFileCount()));
        System.out.println("Directories: " + SIZE_FORMAT.format(stats.getDirectoryCount()));
        System.out.println();
        
        if (stats.getLargestFileSize() > 0) {
            System.out.println("LARGEST FILE:");
            System.out.println("-------------");
            System.out.println("Size: " + formatBytes(stats.getLargestFileSize()));
            System.out.println("File: " + stats.getLargestFileName());
            System.out.println();
        }
        
        if (stats.getExtensionCount() > 0) {
            System.out.println("SIZE BY FILE TYPE:");
            System.out.println("------------------");
            
            // Sort extensions by size (descending)
            sortExtension();
            Pair[] extensions = stats.getExtensionSizes();
            long extCount = stats.getExtensionCount();
            for (int i=0; i< (int)extCount ; i++) {
                double percentage = (double) extensions[i].getSize() / stats.getTotalSize() * 100;
                System.out.printf("%-15s: %15s (%5.1f%%)%n", 
                    extensions[i].getType(), 
                    formatBytes(extensions[i].getSize()), 
                    percentage);
            }
            System.out.println();
        }
        
        System.out.println("═══════════════════════════════════════");
    }
    /**
     * sorts the array etxensionSizes by size
     * O(e^2)
     */
    private void sortExtension(){
        int n = stats.getExtensionSizes().length;
        Pair[] extensionSizes = stats.getExtensionSizes();
        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;

            for (int j = i + 1; j < n; j++) {
                if (extensionSizes[j].getSize() < extensionSizes[minIndex].getSize()) {
                    minIndex = j;
                }
            }

            // Swap if a smaller size was found
            if (minIndex != i) {
                Pair temp = extensionSizes[i];
                extensionSizes[i] = extensionSizes[minIndex];
                extensionSizes[minIndex] = temp;
            }
        }
    }


    /**
     * 
     * @param directory the name of the file or directory
     * @param filename the name of the file the method searches for
     * @return true if the file was found anywhere in the hierarchy, false if the file was not found
     * prints the absolute path of all the locations where filename was found
     *O(n)
     */
    public boolean findFile(String directory, String filename){
             boolean found = false;

        // Check if the fileObject is a directory
        if (directory.isDirectory()) {
            File[] files = fileObject.listFiles();

            if (files != null) {
                for (File file : files) {
                    // If it's a directory, recurse
                    if (file.isDirectory()) {
                        found |= find(file, filename); // Use |= to accumulate true if found
                    } else if (file.getName().equals(filename)) {
                        System.out.println(file.getAbsolutePath());
                        found = true;
                    }
                }
            }
        }

        return found;
    }

    
    /**
     * deletes all the empty files or folders in the hierarchy of name
     * @param name of the file or directory 
     * prints the list of empty files deleted
     * O(n)
     */
    public boolean cleanDirectory(String name){
        Stack<File> stack = new Stack<>();
        List<String> removedItems = new ArrayList<>();
        boolean removedSomething = false;
        File root = new File(name);
        // First pass: collect all files and directories
        stack.push(root);
        List<File> allFiles = new ArrayList<>();

        while (!stack.isEmpty()) {
            File current = stack.pop();
            allFiles.add(current);

            if (current.isDirectory()) {
                File[] children = current.listFiles();
                if (children != null) {
                    for (File child : children) {
                        stack.push(child);
                    }
                }
            }
        }
         // Second pass: process in reverse to ensure children are handled before parents
        Collections.reverse(allFiles);

        for (File file : allFiles) {
            if (file.isFile() && file.length() == 0) {
                if (file.delete()) {
                    removedItems.add(file.getAbsolutePath());
                    removedSomething = true;
                }
            } else if (file.isDirectory()) {
                File[] children = file.listFiles();
                if (children != null && children.length == 0) {
                    if (file.delete()) {
                        removedItems.add(file.getAbsolutePath());
                        removedSomething = true;
                    }
                }
            }
        }

        if (removedSomething) {
            System.out.println("Removed items:");
            for (String item : removedItems) {
                System.out.println(item);
            }
        }

        return removedSomething;
    }

    /**
     * Searches for the given word in all the files in the hierarchy of files/folder under directory
     * @param directory the name of the file or directory
     * @param word the word being looked up
     * prints the files where the word was found and 
     * the number of occurences of the word in each file where the word was found
     *O(n+m)
     */
    public boolean findWord(String directory, String word){
        public static boolean findWord(File fileObject, String word) {
        boolean found = false;

        if (fileObject.isDirectory()) {
            File[] children = fileObject.listFiles();
            if (children != null) {
                for (File child : children) {
                    found |= findWord(child, word); // recurse into subdirectories
                }
            }
        } else if (fileObject.isFile()) {
            int count = countWordInFile(fileObject, word);
            if (count > 0) {
                System.out.println(fileObject.getAbsolutePath() + ": " + count + " occurrence(s)");
                found = true;
            }
        }

        return found;
    }
    //O(w)
    private static int countWordInFile(File file, String word) {
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            String lowerWord = word.toLowerCase();
            while ((line = reader.readLine()) != null) {
                String[] tokens = line.split("\\W+"); // split on non-word characters
                for (String token : tokens) {
                    if (token.equalsIgnoreCase(lowerWord)) {
                        count++;
                    }
                }
            }
                 } catch (IOException e) {
            // Optionally log or handle unreadable files
        }
        return count;
    }
}