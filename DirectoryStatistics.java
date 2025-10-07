/**
     * Statistics class to track directory analysis results
     */
    public class DirectoryStatistics {
        private long totalSize;
        private long fileCount;
        private long directoryCount;
        private long largestFileSize;
        private String largestFileName;
        private Pair[] extensionSizes;
        private long extensionCount;
        /**
         * Default constructor
         */
        public DirectoryStatistics() {
            totalSize = 0;
            fileCount = 0;
            directoryCount = 0;
            largestFileSize = 0;
            largestFileName = "";
            extensionSizes = new Pair[100];
            extensionCount = 0;
        }
        
        /**
         * Getter for totalSize
         * @return the value of totalSize
         */
        public long getTotalSize() { return totalSize; }
        /**
         * Getter for fileCount
         * @return the value of fileCount
         */
        public long getFileCount() { return fileCount; }
        /**
         * Getter for directoryCount
         * @return the value of directoryCount
         */
        public long getDirectoryCount() { return directoryCount; }
        /**
         * Getter for largestFileSize
         * @return the value of largestFileSize
         */
        public long getLargestFileSize() { return largestFileSize; }
        /**
         * Getter for largestFileName
         * @return the value of largestFileName
         */
        public String getLargestFileName() { return largestFileName; }
        /**
         * Getter for extensionSizes
         * @return the reference to the array extensionSizes
         */
        public Pair[] getExtensionSizes() { return extensionSizes; }
        /**
         * Getter for extensionCount
         * @return the value of extensionCount
         */
        public long getExtensionCount() { return extensionCount; }

        /**
         * Increment fileCount
         */
        public void incrementFileCount() { fileCount++; }
        /**
         * Increment directoryCount
         */
        public void incrementDirectoryCount() { directoryCount++; }
        /**
         * adds a given value to totalSize
         * @param size the value to add to totalSize
         */
        public void addToTotalSize(long size) { totalSize+=size; }
        /**
         * update the name and size of the largest file if 
         * the given size is greater that the current largest size
         * @param size the size of the given file
         * @param fileName the name of the given file
         */
        public void updateLargestFile(long size, String fileName) {
            if(size>largestFileSize){
                largestFileName = fileName;
            }
        }
        /**
         * adds a pair (extension, size) to the array extensionSizes
         * if no pair with the value extension is found
         * if a pair is found, add size to the current size of the pair
         * @param extension the name of the extension
         * @param size the given size
         */
        public void addExtensionSize(String extension, long size) {
            for(Pair p:extensionSizes){
                if(p.getType().equals(extension)){
                    p.setSize(p.getSize()+size);
                    break;
                }
            }
            extensionSizes[(int)extensionCount] = new Pair(extension,size);
            extensionCount++;
        }
    }