import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class MovieService {
    private List<Movie> movies;

    public MovieService(List<Movie> movies) {
        this.movies = movies;
    }

    public List<Movie> getAllMovies() {
        return new ArrayList<>(movies);
    }

    public List<Movie> searchByName(String query) {
        List<Movie> result = new ArrayList<>();
        for (Movie movie : movies) {
            if (movie.getName().toLowerCase().contains(query.toLowerCase())) {
                result.add(movie);
            }
        }
        return result;
    }

    public List<Movie> searchByActor(String actorName) {
        List<Movie> result = new ArrayList<>();
        for (Movie movie : movies) {
            for (Actor actor : movie.getCast()) {
                if (actor.getFullName().equalsIgnoreCase(actorName)) {
                    result.add(movie);
                    break;
                }
            }
        }
        return result;
    }

    public List<Movie> searchByDirector(String directorName) {
        List<Movie> result = new ArrayList<>();
        for (Movie movie : movies) {
            if (movie.getDirector().getFullName().equalsIgnoreCase(directorName)) {
                result.add(movie);
            }
        }
        return result;
    }

    public List<Movie> searchByYear(int year) {
        List<Movie> result = new ArrayList<>();
        for (Movie movie : movies) {
            if (movie.getYear() == year) result.add(movie);
        }
        return result;
    }

    public List<Actor> getActorRoles(String actorName) {
        List<Actor> result = new ArrayList<>();
        for (Movie movie : movies) {
            for (Actor actor : movie.getCast()) {
                if (actor.getFullName().equalsIgnoreCase(actorName)) {
                    result.add(actor);
                }
            }
        }
        return result;
    }

    public Map<String, List<String>> getAllActorsAndRoles() {
        Map<String, List<String>> result = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        for (Movie movie : movies) {
            for (Actor actor : movie.getCast()) {
                if (!result.containsKey(actor.getFullName())) {
                    result.put(actor.getFullName(), new ArrayList<String>());
                }
                String roleInfo = movie.getName() + " — " + actor.getRole();
                if (!result.get(actor.getFullName()).contains(roleInfo)) {
                    result.get(actor.getFullName()).add(roleInfo);
                }
            }
        }
        return result;
    }

    public List<Movie> sortByName(boolean ascending) {
        List<Movie> result = getAllMovies();
        Collections.sort(result, new Comparator<Movie>() {
            public int compare(Movie a, Movie b) {
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });
        if (!ascending) Collections.reverse(result);
        return result;
    }

    public List<Movie> sortByYear(boolean ascending) {
        List<Movie> result = getAllMovies();
        Collections.sort(result, new Comparator<Movie>() {
            public int compare(Movie a, Movie b) {
                return Integer.compare(a.getYear(), b.getYear());
            }
        });
        if (!ascending) Collections.reverse(result);
        return result;
    }

    public List<Movie> sortByDirector(boolean ascending) {
        List<Movie> result = getAllMovies();
        Collections.sort(result, new Comparator<Movie>() {
            public int compare(Movie a, Movie b) {
                return a.getDirector().getFullName()
                        .compareToIgnoreCase(b.getDirector().getFullName());
            }
        });
        if (!ascending) Collections.reverse(result);
        return result;
    }

    public List<Movie> sortSelection(List<Movie> selection, int field, boolean ascending) {
        List<Movie> result = new ArrayList<>(selection);
        Comparator<Movie> comparator;

        if (field == 1) {
            comparator = new Comparator<Movie>() {
                public int compare(Movie a, Movie b) {
                    return a.getYear() - b.getYear();
                }
            };
        } else if (field == 2) {
            comparator = new Comparator<Movie>() {
                public int compare(Movie a, Movie b) {
                    return a.getName().compareToIgnoreCase(b.getName());
                }
            };
        } else {
            comparator = new Comparator<Movie>() {
                public int compare(Movie a, Movie b) {
                    return a.getDirector().getFullName()
                            .compareToIgnoreCase(b.getDirector().getFullName());
                }
            };
        }

        Collections.sort(result, comparator);
        if (!ascending) Collections.reverse(result);
        return result;
    }
}
