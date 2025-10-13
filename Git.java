import java.io.*;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.FieldPosition;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

class Git {
    public static void main(String[] args) {
        initializeRepo();
        clearObjects();
        clearIndex();
        try {
            indexFile("FileFolder/subfolder/textfile2.txt");
            indexFile("FileFolder/subfolder/textfile3.txt");
            indexFile("FileFolder/finalfile.txt");
            indexFile("FileFolder/textfile1.txt");
            makeIndexTree();
            // makeCommit("ziddy", "AJ is amazing at coding ty gng");
        } catch (Exception e) {
        }
        // GitTester.testBlob();
        // try {
        // indexFile("file.txt");
        // indexFile("duck.txt");
        // indexFile("hamlet.txt");
        // } catch (FileNotFoundException e) {
        // e.printStackTrace();
        // }
        // try (BufferedWriter bw = new BufferedWriter(new FileWriter(new File("hamlet.txt")))) {
        // bw.write("Alas poor Yorick!\nI knew him Horatio\nA fellow of infinite jest");
        // } catch (IOException e) {
        // e.printStackTrace();
        // }
        // try {
        // blobFile("hamlet.txt");
        // indexFile("hamlet.txt");
        // } catch (FileNotFoundException e) {
        // e.printStackTrace();
        // }
        // makeIndexTree();
        // clearObjects();
        // clearIndex();
    }

    public static void initializeRepo() {
        boolean alreadyInitialized = true;
        File gitRepo = new File("git");
        if (!gitRepo.exists()) {
            gitRepo.mkdir();
            alreadyInitialized = false;
        }
        File objectRepo = new File("git/objects");
        if (!objectRepo.exists()) {
            objectRepo.mkdir();
            alreadyInitialized = false;
        }
        File indexFile = new File("git/index");
        if (!indexFile.exists()) {
            try {
                indexFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
            alreadyInitialized = false;
        }
        File headFile = new File("git/HEAD");
        if (!headFile.exists()) {
            try {
                headFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
            alreadyInitialized = false;
        }
        if (!alreadyInitialized) {
            System.out.println("Git Repository Created");
        } else {
            System.out.println("Git Repository Already Exists");
        }
    }

    public static String hashTree(String dirPath) throws FileNotFoundException {
        File directory = new File(dirPath);
        if (!directory.exists() || !directory.isDirectory()) {
            throw new FileNotFoundException("This is not a directory");
        }
        StringBuilder treeContentBuilder = new StringBuilder();
        try {
            File[] children = directory.listFiles();
            for (File eachChild : children) {
                String childPath = eachChild.getPath();
                if (eachChild.isFile()) {
                    String childHash = blobFile(childPath);
                    treeContentBuilder.append("blob " + childHash + " " + childPath + "\n");
                } else {
                    String subTreeHash = hashTree(eachChild.getPath());
                    treeContentBuilder.append("tree " + subTreeHash + " " + childPath + "\n");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
        String treeContent = treeContentBuilder.toString();

        // Gets rid of final newline but check first if content is empty
        if (treeContent.length() > 0) {
            treeContent = treeContent.substring(0, treeContent.length() - 1);
        }

        String treeHash = hashContent(treeContent);
        String treeObjPath = "git/objects/" + treeHash;
        File treeObject = new File(treeObjPath);
        if (!treeObject.exists()) {
            try {
                treeObject.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(treeObject))) {
            bw.write(treeContent);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return treeHash;
    }

    public static String hashFile(String filePath) {
        try {
            String content = extractContent(filePath);
            return hashContent(content);
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }

    public static String extractContent(String filePath) throws FileNotFoundException {
        File f = new File(filePath);
        if (!f.exists()) {
            throw new FileNotFoundException("File doesn't exist");
        }
        StringBuilder content = new StringBuilder();
        String line = "";
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            line = br.readLine();
            while (line != null) {
                content.append(line);
                line = br.readLine();
                if (line != null) {
                    content.append("\n");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return content.toString();
    }

    public static String hashContent(String content) {
        byte[] hashVal = new byte[0];
        try {
            hashVal = getSHA(content);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }

        String hexaHash = toHexString(hashVal);

        return hexaHash;
    }

    public static byte[] getSHA(String input) throws NoSuchAlgorithmException {
        // Static getInstance method is called with hashing SHA
        MessageDigest md = MessageDigest.getInstance("SHA-1");

        // digest() method called
        // to calculate message digest of an input
        // and return array of byte
        return md.digest(input.getBytes(StandardCharsets.UTF_8));
    }

    public static String toHexString(byte[] hash) {
        // Convert byte array into signum representation
        BigInteger number = new BigInteger(1, hash);

        // Convert message digest into hex value
        StringBuilder hexString = new StringBuilder(number.toString(16));

        // Pad with leading zeros
        while (hexString.length() < 40) {
            hexString.insert(0, '0');
        }

        return hexString.toString();
    }

    public static String blobFile(String filePath) throws FileNotFoundException {
        String hashedFile = hashFile(filePath);
        if (hashedFile.equals("")) {
            throw new FileNotFoundException();
        }
        String blobFilePath = "git/objects/" + hashedFile;
        File blobFile = new File(blobFilePath);
        if (!blobFile.exists()) {
            try {
                blobFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
                return "";
            }
        }
        try (BufferedReader br = new BufferedReader(new FileReader(new File(filePath)))) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(blobFile))) {
                String line = br.readLine();
                while (line != null) {
                    bw.write(line);
                    line = br.readLine();
                    if (line != null) {
                        bw.write("\n");
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
                return "";
            }
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
        return hashedFile;
    }



    public static void indexFile(String filePath) throws FileNotFoundException {
        String hashedFile = hashFile(filePath);
        if (hashedFile.equals("")) {
            throw new FileNotFoundException();
        }
        File indexFile = new File("git/index");
        int existingFileLine = -1;
        boolean isIndexEmpty = true;
        try (BufferedReader br = new BufferedReader(new FileReader(indexFile))) {
            int lineCount = 0;
            String line = br.readLine();
            while (line != null) {
                isIndexEmpty = false;
                if (line.split(" ")[1].equals(filePath)) {
                    existingFileLine = lineCount;
                    break;
                }
                lineCount += 1;
                line = br.readLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        Path indexPath = Paths.get("git/index");
        String newIndexLine = hashedFile + " " + filePath;
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(indexFile, true))) {
            if (existingFileLine > -1) {
                List<String> fileContent =
                        new ArrayList<>(Files.readAllLines(indexPath, StandardCharsets.UTF_8));
                fileContent.set(existingFileLine, newIndexLine);

                clearIndex();

                bw.write(fileContent.get(0));
                for (int i = 1; i < fileContent.size(); i++) {
                    bw.write("\n");
                    bw.write(fileContent.get(i));
                }
            } else {
                if (!isIndexEmpty) {
                    bw.write("\n");
                }
                bw.write(newIndexLine);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String makeIndexTree() {
        File indexFile = new File("git/index");
        ArrayList<ObjectEntry> workingList = new ArrayList<ObjectEntry>();
        try (BufferedReader br = new BufferedReader(new FileReader(indexFile))) {
            String line = br.readLine();
            while (line != null) {
                String[] objectData = line.split(" ");
                workingList.add(new ObjectEntry("blob", objectData[0], objectData[1]));
                line = br.readLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        sortEntries(workingList);
        String leafMostDirPath;
        while (!isWorkingListDone(workingList)) {
            leafMostDirPath = findLeafMostDir(workingList);
            workingList = hashLeafMostDir(leafMostDirPath, workingList);
        }
        workingList = hashLeafMostDir("", workingList);
        return workingList.get(0).toString().substring(5, 45);
    }

    public static ArrayList<ObjectEntry> hashLeafMostDir(String leafMostDirPath,
            ArrayList<ObjectEntry> workingList) {
        int firstLeafIndex = 0;
        for (int i = 0; i < workingList.size(); i++) {
            ObjectEntry eachObject = workingList.get(i);
            String objectPath = eachObject.objectPath;
            if (objectPath.indexOf(leafMostDirPath) == 0) {
                firstLeafIndex = i;
                break;
            }
        }
        int lastLeafIndex = firstLeafIndex;
        for (int i = firstLeafIndex + 1; i < workingList.size(); i++) {
            ObjectEntry eachObject = workingList.get(i);
            String objectPath = eachObject.objectPath;
            if (objectPath.indexOf(leafMostDirPath) != 0) {
                break;
            }
            lastLeafIndex += 1;
        }
        StringBuilder childrenBuilder = new StringBuilder();
        for (int i = firstLeafIndex; i < lastLeafIndex + 1; i++) {
            ObjectEntry eachObject = workingList.get(i);
            String objectPath = eachObject.objectPath;
            File leafFile = new File(objectPath);
            if (leafFile.isFile()) {
                File objectFile = new File("git/objects/" + eachObject.hash);
                if (!objectFile.exists()) {
                    try {
                        blobFile(objectPath);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                    }
                }
            }
            childrenBuilder.append(eachObject.toString() + "\n");
        }
        String children = childrenBuilder.toString();

        // Remove last newline
        children = children.substring(0, children.length() - 1);
        String childrenHash = hashContent(children);
        File treeObject = new File("git/objects/" + childrenHash);
        try (BufferedWriter bw = new BufferedWriter(new PrintWriter(treeObject))) {
            bw.write(children);
        } catch (IOException e) {
            e.printStackTrace();
        }
        ObjectEntry newTree = new ObjectEntry("tree", childrenHash,
                leafMostDirPath.length() == 0 ? "(root)" : leafMostDirPath);
        ArrayList<ObjectEntry> newWorkingList = new ArrayList<ObjectEntry>();
        newWorkingList.addAll(workingList.subList(0, firstLeafIndex));
        newWorkingList.add(newTree);
        newWorkingList.addAll(workingList.subList(lastLeafIndex + 1, workingList.size()));
        return newWorkingList;
    }

    public static String findLeafMostDir(ArrayList<ObjectEntry> workingList) {
        String leafMostDirPath = workingList.get(0).parentPath;
        for (int i = 1; i < workingList.size(); i++) {
            String newDirPath = workingList.get(i).parentPath;
            if (ObjectEntry.getPathDepth(leafMostDirPath) < ObjectEntry.getPathDepth(newDirPath)) {
                leafMostDirPath = newDirPath;
            }
        }
        return leafMostDirPath;
    }

    // Returns true if the working list is full of only directories/files of depth 0
    public static boolean isWorkingListDone(ArrayList<ObjectEntry> workingList) {
        for (int i = 0; i < workingList.size(); i++) {
            if (workingList.get(i).objectPath.contains("/")) {
                return false;
            }
        }
        return true;
    }

    public static void sortEntries(ArrayList<ObjectEntry> workingList) {
        if (workingList.size() <= 1) {
            return;
        }
        int splitIndex = workingList.size() / 2;
        ArrayList<ObjectEntry> leftArray =
                new ArrayList<ObjectEntry>(workingList.subList(0, splitIndex));
        ArrayList<ObjectEntry> rightArray =
                new ArrayList<ObjectEntry>(workingList.subList(splitIndex, workingList.size()));
        sortEntries(leftArray);
        sortEntries(rightArray);
        int leftIndex = 0;
        int rightIndex = 0;
        int totalIndex = 0;
        while (leftIndex < leftArray.size() && rightIndex < rightArray.size()) {
            if (leftArray.get(leftIndex).objectPath
                    .compareTo(rightArray.get(rightIndex).objectPath) <= 0) {
                workingList.set(totalIndex, leftArray.get(leftIndex));
                leftIndex += 1;
            } else {
                workingList.set(totalIndex, rightArray.get(rightIndex));
                rightIndex += 1;
            }
            totalIndex += 1;
        }
        while (leftIndex < leftArray.size()) {
            workingList.set(totalIndex, leftArray.get(leftIndex));
            leftIndex += 1;
            totalIndex += 1;
        }
        while (rightIndex < rightArray.size()) {
            workingList.set(totalIndex, rightArray.get(rightIndex));
            rightIndex += 1;
            totalIndex += 1;
        }
    }

    public static void clearObjects() {
        File objDir = new File("git/objects");
        File[] objects = objDir.listFiles();
        for (File eachObj : objects) {
            if (eachObj.isFile()) {
                eachObj.delete();
            }
        }
    }

    public static void clearIndex() {
        File indexFile = new File("git/index");
        try (FileWriter fw = new FileWriter(indexFile)) {
            fw.write("");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void clearHEAD() {
        File indexFile = new File("git/HEAD");
        try (FileWriter fw = new FileWriter(indexFile)) {
            fw.write("");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String makeCommit(String author, String message) {
        StringBuilder commitString = new StringBuilder();
        // tree
        commitString.append("tree: ");
        commitString.append(makeIndexTree());
        commitString.append("\n");

        // parent
        try {
            StringBuilder head = new StringBuilder();
            FileReader r = new FileReader("git/HEAD");
            while (r.ready()) {
                head.append((char) r.read());
            }
            r.close();
            if (!head.isEmpty()) {
                commitString.append("parent: ");
                commitString.append(head);
                commitString.append("\n");
            }
        } catch (IOException e) {
            System.out.println("aight bro just run the initializeRepo() already");
        }

        // author
        commitString.append("author: ");
        commitString.append(author);
        commitString.append("\n");

        // date
        Date date = new Date();
        commitString.append("date: ");
        commitString.append(date);
        commitString.append("\n");

        // message
        commitString.append("message: ");
        commitString.append(message);

        String hash = hashContent(commitString.toString());
        File commitObj = new File("git/objects/" + hash);
        try {
            commitObj.createNewFile();
            FileWriter headWriter = new FileWriter("git/HEAD");
            headWriter.write(hash);
            headWriter.close();
            FileWriter commitWriter = new FileWriter(commitObj);
            commitWriter.write(commitString.toString());
            commitWriter.close();
            return hash;
        } catch (IOException e) {
            System.out.println("idk man it's joever");
        }

        return null;
    }
}
