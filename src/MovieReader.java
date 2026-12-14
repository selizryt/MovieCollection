import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MovieReader {

    public String readFile(String fileName) throws FileNotFoundException {
        String json = "";
        Scanner scanner = new Scanner(new File(fileName), "UTF-8");

        while (scanner.hasNextLine()) {
            json += scanner.nextLine() + "\n";
        }

        scanner.close();
        return json;
    }

    // Находит закрывающую скобку объекта или массива с учётом вложенности и кавычек.
    private int findClosing(String text, int openingIndex, char opening, char closing) {
        int level = 0;
        boolean inString = false;
        boolean escaped = false;

        for (int i = openingIndex; i < text.length(); i++) {
            char c = text.charAt(i);

            if (inString) {
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    inString = false;
                }
            } else {
                if (c == '"') {
                    inString = true;
                } else if (c == opening) {
                    level++;
                } else if (c == closing) {
                    level--;
                    if (level == 0) return i;
                }
            }
        }
        return -1;
    }

    private List<String> splitObjects(String arrayText) {
        List<String> objects = new ArrayList<>();
        int i = 0;

        while (i < arrayText.length()) {
            if (arrayText.charAt(i) == '{') {
                int end = findClosing(arrayText, i, '{', '}');
                if (end == -1) break;
                objects.add(arrayText.substring(i, end + 1));
                i = end + 1;
            } else {
                i++;
            }
        }
        return objects;
    }

    private String getString(String object, String key) {
        String search = "\"" + key + "\"";
        int keyIndex = object.indexOf(search);
        if (keyIndex == -1) return "";

        int colon = object.indexOf(':', keyIndex);
        int start = object.indexOf('"', colon + 1);
        if (colon == -1 || start == -1) return "";

        String result = "";
        boolean escaped = false;
        for (int i = start + 1; i < object.length(); i++) {
            char c = object.charAt(i);
            if (escaped) {
                if (c == 'n') result += '\n';
                else if (c == 't') result += '\t';
                else result += c;
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                return result;
            } else {
                result += c;
            }
        }
        return result;
    }

    private int getNumber(String object, String key) {
        String search = "\"" + key + "\"";
        int keyIndex = object.indexOf(search);
        if (keyIndex == -1) return 0;
        int colon = object.indexOf(':', keyIndex);
        int start = colon + 1;

        while (start < object.length() && Character.isWhitespace(object.charAt(start))) start++;

        int end = start;
        while (end < object.length() && Character.isDigit(object.charAt(end))) end++;

        if (start == end) return 0;
        return Integer.parseInt(object.substring(start, end));
    }

    public List<Movie> readMovies(String json) {
        List<Movie> movies = new ArrayList<>();

        int moviesKey = json.indexOf("\"movies\"");
        if (moviesKey == -1) return movies;

        int arrayStart = json.indexOf('[', moviesKey);
        if (arrayStart == -1) return movies;
        int arrayEnd = findClosing(json, arrayStart, '[', ']');
        if (arrayEnd == -1) return movies;

        String moviesArray = json.substring(arrayStart + 1, arrayEnd);
        List<String> movieObjects = splitObjects(moviesArray);

        for (String movieObject : movieObjects) {
            String name = getString(movieObject, "name");
            int year = getNumber(movieObject, "year");
            String description = getString(movieObject, "description");

            int directorKey = movieObject.indexOf("\"director\"");
            int directorStart = movieObject.indexOf('{', directorKey);
            int directorEnd = findClosing(movieObject, directorStart, '{', '}');
            String directorText = movieObject.substring(directorStart, directorEnd + 1);
            Director director = new Director(getString(directorText, "fullName"));

            int castKey = movieObject.indexOf("\"cast\"");
            int castStart = movieObject.indexOf('[', castKey);
            int castEnd = findClosing(movieObject, castStart, '[', ']');
            String castText = movieObject.substring(castStart + 1, castEnd);

            List<Actor> cast = new ArrayList<>();
            List<String> actorObjects = splitObjects(castText);
            for (String actorObject : actorObjects) {
                cast.add(new Actor(
                        getString(actorObject, "fullName"),
                        getString(actorObject, "role")
                ));
            }

            movies.add(new Movie(name, year, description, director, cast));
        }
        return movies;
    }
}
