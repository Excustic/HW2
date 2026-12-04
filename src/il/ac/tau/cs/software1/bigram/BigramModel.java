package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.util.Locale;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    //////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    //////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     * - a token with at least one English letter -> the token in lowercase
     * - a token made only of digits (an integer) -> SOME_NUM
     * - anything else is not a legal word -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * 
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    // Since Arrays is not allowed I'll create a dummy helper.
    // Usually in a normal project this would be under a utils class.
    public static String[] trimArray(String[] arr, int size) {
        String[] res = new String[size];
        for (int i = 0; i < size; i++) {
            res[i] = arr[i];
        }

        return res;
    }

    //////////////////////////////////////////////
    // Questions 1 - 5: implement these
    //////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * 
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        File inputFile = new File(fileName);
        Reader fileReader = new FileReader(inputFile);
        BufferedReader reader = new BufferedReader(fileReader);
        String line = reader.readLine();
        String[] lineTokens;
        int index = 0;
        String[] vocabulary = new String[MAX_VOCABULARY_SIZE];

        while (line != null) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                lineTokens = trimmed.split("\\s+");
                for (String token : lineTokens) {
                    var res = normalizeWord(token);
                    if (res != null) {
                        if (index < MAX_VOCABULARY_SIZE && findIndex(vocabulary, res) == ELEMENT_NOT_FOUND) {
                            vocabulary[index++] = res;
                        } else if (index == MAX_VOCABULARY_SIZE)
                            break;
                    }
                }
                if (index == MAX_VOCABULARY_SIZE)
                    break;
            }
            line = reader.readLine();
        }

        fileReader.close();
        reader.close();
        return trimArray(vocabulary, index);
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * 
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        int[][] bigramCounts;
        bigramCounts = new int[vocabulary.length][vocabulary.length];
        File inputFile = new File(fileName);
        Reader fileReader = new FileReader(inputFile);
        BufferedReader reader = new BufferedReader(fileReader);
        String line = reader.readLine();
        String[] lineTokens;
        String prev = null, curr = null;
        int prevIdx = ELEMENT_NOT_FOUND, currIdx = ELEMENT_NOT_FOUND;

        while (line != null) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                lineTokens = trimmed.split("\\s+");
                prev = normalizeWord(lineTokens[0]);
                prevIdx = findIndex(vocabulary, prev);
                for (int i = 1; i < lineTokens.length; i++) {
                    curr = normalizeWord(lineTokens[i]);
                    currIdx = findIndex(vocabulary, curr);
                    if (curr == null || currIdx == ELEMENT_NOT_FOUND) {
                        // do nothing
                    } else if (prev != null && prevIdx != ELEMENT_NOT_FOUND) {
                        bigramCounts[prevIdx][currIdx] += 1;
                    }
                    prev = curr;
                    prevIdx = currIdx;
                }
            }
            line = reader.readLine();
        }
        fileReader.close();
        reader.close();
        return bigramCounts;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        BufferedWriter writer = new BufferedWriter(new FileWriter(fileName + VOC_FILE_SUFFIX));
        writer.write(mVocabulary.length + " words");
        writer.newLine();
        for (int i = 0; i < mVocabulary.length; i++) {
            writer.write(i + "," + mVocabulary[i]);
            writer.newLine();
        }
        writer.close();
        writer = new BufferedWriter(new FileWriter(fileName + COUNTS_FILE_SUFFIX));
        for (int i = 0; i < mBigramCounts.length; i++) {
            for (int j = 0; j < mBigramCounts.length; j++) {
                if (mBigramCounts[i][j] != 0) {
                    writer.write(String.format("%d,%d:%d", i, j, mBigramCounts[i][j]));
                    writer.newLine();
                }
            }
        }
        writer.close();
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        BufferedReader reader = new BufferedReader(new FileReader(fileName + VOC_FILE_SUFFIX));
        String line = reader.readLine();
        int length = Integer.parseInt(line.split(" ")[0]);
        mVocabulary = new String[length];
        for (int i = 0; i < length; i++) {
            line = reader.readLine();
            int commaIdx = line.indexOf(',');
            mVocabulary[i] = line.substring(commaIdx + 1);
        }
        reader.close();
        reader = new BufferedReader(new FileReader(fileName + COUNTS_FILE_SUFFIX));
        mBigramCounts = new int[mVocabulary.length][mVocabulary.length];
        line = reader.readLine();
        while (line != null) {
            String[] parts = line.split(":");
            String[] indices = parts[0].split(",");
            int i = Integer.parseInt(indices[0]);
            int j = Integer.parseInt(indices[1]);
            int count = Integer.parseInt(parts[1]);
            mBigramCounts[i][j] = count;
            line = reader.readLine();
        }
        reader.close();
    }

    /*
     * @pre: sentence is in lowercase
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @pre: each two words in the sentence are separated with a single space
     * 
     * @post: if sentence is probable, according to the model, $ret = true, else,
     * $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        if (sentence == null || sentence.isEmpty())
            return true;
        String[] tokens = sentence.split(" ", -1);
        for (int i = 1; i < tokens.length; i++) {
            if (getWordIndex(tokens[i - 1]) == ELEMENT_NOT_FOUND ||
                    getWordIndex(tokens[i]) == ELEMENT_NOT_FOUND ||
                    getBigramCount(tokens[i - 1], tokens[i]) == 0)
                return false;
        }
        return getWordIndex(tokens[0]) != ELEMENT_NOT_FOUND;
    }

    //////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    //////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of
     * word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words
     * does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = the word with the lowest vocabulary index that appears most
     * frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * 
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise
     * calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = w implies that w is the word with the largest
     * cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
