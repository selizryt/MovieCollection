import java.io.FileNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        MovieReader reader = new MovieReader();
        List<Movie> movies;

        try {
            String json = reader.readFile("movies.json");
            movies = reader.readMovies(json);
        } catch (FileNotFoundException e) {
            System.out.println("Не найден movies.json. Положите файл в корень проекта.");
            return;
        }

        if (movies.isEmpty()) {
            System.out.println("Фильмы не загружены. Проверьте структуру movies.json.");
            return;
        }

        MovieService service = new MovieService(movies);
        System.out.println("Загружено фильмов: " + movies.size());

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Выберите действие: ");
            String choice = input.nextLine();

            switch (choice) {
                case "1":
                    printMovies(service.getAllMovies());
                    break;
                case "2":
                    System.out.print("Введите название или часть названия: ");
                    printMovies(service.searchByName(input.nextLine()));
                    break;
                case "3":
                    sortMenu(service, 1);
                    break;
                case "4":
                    sortMenu(service, 2);
                    break;
                case "5":
                    sortMenu(service, 3);
                    break;
                case "6":
                    System.out.print("Введите имя актёра: ");
                    printMovies(service.searchByActor(input.nextLine()));
                    break;
                case "7":
                    System.out.print("Введите имя режиссёра: ");
                    printMovies(service.searchByDirector(input.nextLine()));
                    break;
                case "8":
                    System.out.print("Введите год: ");
                    try {
                        int year = Integer.parseInt(input.nextLine());
                        printMovies(service.searchByYear(year));
                    } catch (NumberFormatException e) {
                        System.out.println("Год должен быть числом.");
                    }
                    break;
                case "9":
                    showActorRoles(service);
                    break;
                case "10":
                    showAllActors(service);
                    break;
                case "0":
                    running = false;
                    System.out.println("Программа завершена.");
                    break;
                default:
                    System.out.println("Нет такого пункта меню.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n========== КОЛЛЕКЦИЯ ФИЛЬМОВ ==========");
        System.out.println("1. Показать все фильмы");
        System.out.println("2. Поиск по названию");
        System.out.println("3. Сортировка по году");
        System.out.println("4. Сортировка по названию");
        System.out.println("5. Сортировка по режиссёру");
        System.out.println("6. Поиск фильмов по актёру");
        System.out.println("7. Поиск фильмов по режиссёру");
        System.out.println("8. Поиск фильмов по году");
        System.out.println("9. Фильмы и роли актёра");
        System.out.println("10. Все актёры без повторений и их роли");
        System.out.println("0. Выход");
    }

    private static void printMovies(List<Movie> movies) {
        if (movies.isEmpty()) {
            System.out.println("Ничего не найдено.");
            return;
        }
        for (Movie movie : movies) {
            System.out.println("\n" + movie);
            System.out.println("Актёры:");
            for (Actor actor : movie.getCast()) {
                System.out.println("  " + actor.getFullName() + " — " + actor.getRole());
            }
        }
    }

    private static void sortMenu(MovieService service, int field) {
        System.out.print("1 — по возрастанию, 2 — по убыванию: ");
        String direction = input.nextLine();
        if (!direction.equals("1") && !direction.equals("2")) {
            System.out.println("Неверный выбор.");
            return;
        }
        boolean ascending = direction.equals("1");
        List<Movie> result;

        if (field == 1) result = service.sortByYear(ascending);
        else if (field == 2) result = service.sortByName(ascending);
        else result = service.sortByDirector(ascending);

        printMovies(result);
    }

    private static void showActorRoles(MovieService service) {
        System.out.print("Введите имя актёра: ");
        String name = input.nextLine();
        List<Actor> actors = service.getActorRoles(name);

        if (actors.isEmpty()) {
            System.out.println("Актёр не найден.");
            return;
        }

        for (Actor actor : actors) {
            System.out.println(actor.getFullName() + " — " + actor.getRole());
        }
    }

    private static void showAllActors(MovieService service) {
        Map<String, List<String>> actors = service.getAllActorsAndRoles();
        for (String actorName : actors.keySet()) {
            System.out.println("\n" + actorName + ":");
            for (String role : actors.get(actorName)) {
                System.out.println("  " + role);
            }
        }
    }
}
