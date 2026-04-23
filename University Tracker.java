import java.io.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Project3 {
    public static class User {
        private String username;
        private String password;

        public User(String username, String password) {
            this.username = username;
            this.password = password;

        }

        public String getUsername() {
            return username;
        }

        public String getPassword() {
            return password;
        }
    }
    static class CustomPriorityQueue<E> {
        private final Comparator<E> comparator;
        private final CustomList<E> elements;
        public CustomPriorityQueue(Comparator<E> comparator) {
            this.comparator = comparator;
            this.elements = new CustomList<>();
        }
        public void add(E element) {
            elements.add(element);
        }
        public boolean isEmpty() {
            return elements.isEmpty();
        }
        public int size() {
            return elements.size();
        }
        public CustomList<E> elements() {
            CustomList<E> list = new CustomList<>();
            for(int i=0;i<elements.size();i++) {
                list.add(elements.get(i));
            }
            return list;
        }
    }

    static class CustomHashMap {
        private Entry[] table;
        private static final int INITIAL_CAPACITY = 16;
        private int size = 0;

        public CustomHashMap() {
            table = new Entry[INITIAL_CAPACITY];
        }

        public void put(String key, User value) {
            int hash = Math.abs(key.hashCode() % table.length);
            if (table[hash] == null) {
                table[hash] = new Entry(key, value);
                size++;
            } else {
                Entry entry = table[hash];
                while (entry.next != null) {
                    if (entry.key.equals(key)) {
                        entry.value = value;
                        return;
                    }
                    entry = entry.next;
                }
                if (entry.key.equals(key)) {
                    entry.value = value;
                } else {
                    entry.next = new Entry(key, value);
                    size++;
                }
            }
        }

        public User get(String key) {
            int hash = key.hashCode() % table.length;
            Entry entry = table[hash];
            while (entry != null) {
                if (entry.key.equals(key)) {
                    return entry.value;
                }
                entry = entry.next;
            }
            return null;
        }

        public boolean containsKey(String key) {
            int hash = Math.abs(key.hashCode() % table.length);
            Entry entry = table[hash];
            while (entry != null) {
                if (entry.key.equals(key)) {
                    return true;
                }
                entry = entry.next;
            }
            return false;
        }

        private class Entry {
            private String key;
            private User value;
            private Entry next;

            public Entry(String key, User value) {
                this.key = key;
                this.value = value;
                this.next = null;
            }
        }
    }
    static class CustomList<E> {
        private Object[] elements;
        private int size;
        private static final int DEFAULT_CAPACITY = 15;

        public CustomList() {
            elements = new Object[DEFAULT_CAPACITY];
            size = 0;
        }

        public void add(E element) {
            if (size == elements.length) {
                increaseCapacity();
            }
            elements[size++] = element;
        }

        private void increaseCapacity() {
            int newCapacity = elements.length * 2;
            Object[] newElements = new Object[newCapacity];
            System.arraycopy(elements, 0, newElements, 0, size);
            elements = newElements;
        }

        public E get(int index) {
            if (index < 0 || index >= size) {
                throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
            }
            return (E) elements[index];
        }

        public int size() {
            return size;
        }

        public boolean isEmpty() {
            return size == 0;
        }
        public boolean contains(E element) {
            for (int i=0;i<size;i++) {
                if (elements[i].equals(element)) {
                    return true;
                }
            }
            return false;
        }
    }


    static class CustomLinkedList<T> {
        private Node<T> head;
        private int size;

        private static class Node<T> {
            T data;
            Node<T> next;

            Node(T data) {
                this.data = data;
                this.next = null;
            }
        }

        public void add(T data) {
            if (head == null) {
                head = new Node<>(data);
            } else {
                Node<T> current = head;
                while (current.next != null) {
                    current = current.next;
                }
                current.next = new Node<>(data);
            }
            size++;
        }

        public T peek() {
            if (head == null) {
                return null;
            }
            return head.data;
        }

        public T poll() {
            if (head == null) {
                return null;
            }
            T data = head.data;
            head = head.next;
            size--;
            return data;
        }

        public boolean isEmpty() {
            return size == 0;
        }
    }

    static class LoginSystem {
        private File f;
        private CustomHashMap users = new CustomHashMap();
        private int max_login_attempts = 3;

        public LoginSystem() {
            this.f = new File("C:\\Users\\Hp\\IdeaProjects\\Project1\\out\\production\\Project1\\users.txt");
            load_users();
        }

        private void load_users() {
            if (!f.exists()) {
                try {
                    f.createNewFile();
                } catch (IOException e) {
                    System.out.println("Error creating new file: " + e.getMessage());
                }
            }
            try (BufferedReader reader = new BufferedReader(new FileReader(f))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    users.put(parts[0], new User(parts[0], parts[1]));
                }
            } catch (IOException e) {
                System.out.println("Error loading users from file: " + e.getMessage());
            }
        }

        private void save_users() {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(f))) {
                for (CustomHashMap.Entry entry : users.table) {
                    if (entry != null) {
                        writer.write(entry.key + "," + entry.value.getPassword() + "\n");
                    }
                }
            } catch (IOException e) {
                System.out.println("Error saving users to file: " + e.getMessage());
            }
        }

        public void addUser(String username, String password) {
            if (!users.containsKey(username)) {
                users.put(username, new User(username, password));
                save_users();
            } else {
                System.out.println("Username already exists. Please choose a different username.");
            }
        }

        public boolean login(String username, String password) {
            User user = users.get(username);
            return user != null && user.getPassword().equals(password);
        }

        public void registerUser() {
            Scanner scanner = new Scanner(System.in);
            String username, password;
            while (true) {
                System.out.print("Enter new username: ");
                username = scanner.nextLine();
                if (users.containsKey(username)) {
                    System.out.println("Username already exists. Please choose a different username.");
                } else {
                    break;
                }
            }
            while (true) {
                System.out.print("Enter new password: ");
                password = scanner.nextLine();
                if (password.isEmpty()) {
                    System.out.println("Password cannot be empty.");
                } else {
                    break;
                }
            }
            addUser(username, password);
            System.out.println("Registration successful.");
        }

        public void check() {
            Scanner scanner = new Scanner(System.in);
            int attempts = 0;
            while (attempts < max_login_attempts) {
                System.out.println("Enter 1 for login and 2 for registration");

                int choice = scanner.nextInt();
                scanner.nextLine();
                if (choice == 1) {
                    System.out.print("Enter username: ");
                    String username = scanner.nextLine();
                    System.out.print("Enter password: ");
                    String password = scanner.nextLine();

                    if (login(username, password)) {
                        System.out.println("Login successful!");
                        return;
                    } else {
                        attempts++;
                        System.out.println("Login failed. Invalid username or password.");
                    }
                } else if (choice == 2) {
                    registerUser();
                    return;
                } else {
                    System.out.println("Invalid choice.");
                }
            }
            System.out.println("Maximum attempts reached. Exiting....");
            System.exit(0);
        }


        public static void main(String[] args) {
            Scanner s = new Scanner(System.in);
            Graph graph = new Graph();
            System.out.print("\n\n");
            System.out.print("\t\t\t\t\t\t\t\t __| |____________________________________________| |__\n");
            System.out.print("\t\t\t\t\t\t\t\t(__   ____________________________________________   __)\n");
            System.out.print("\t\t\t\t\t\t\t\t   | |                                            | |\n");
            System.out.print("\t\t\t\t\t\t\t\t   | |                                            | |\n");
            System.out.print("\t\t\t\t\t\t\t\t   | |                                            | |\n");
            System.out.print("\t\t\t\t\t\t\t\t   | |             Welcome To The:                | |\n");
            System.out.print("\t\t\t\t\t\t\t\t   | |         Fast Transport System              | |\n");
            System.out.print("\t\t\t\t\t\t\t\t   | |                                            | |\n");
            System.out.print("\t\t\t\t\t\t\t\t   | |                                            | |\n");
            System.out.print("\t\t\t\t\t\t\t\t __| |____________________________________________| |__\n");
            System.out.print("\t\t\t\t\t\t\t\t(__   ____________________________________________   __)\n");
            System.out.print("\t\t\t\t\t\t\t\t   | |                                            | |\n");
            LoginSystem loginSystem = new LoginSystem();

            loginSystem.check();

            int choice;
            do {
                System.out.println("Menu:");
                System.out.println("Enter 1 for listing all the routes");
                System.out.println("Enter 2 for listing the stops of a specific route");
                System.out.println("Enter 3 to inquire about the route number(Please enter the stop name)");
                System.out.println("Enter 4 to see the times of a specific route: ");
                System.out.println("Enter 5 to track the bus(by route no.)");
                System.out.println("Enter 6 to obtain point info: ");
                System.out.println("Enter 7 to exit: ");
                choice = s.nextInt();
                switch (choice) {
                    case 1:
                        System.out.println("All routes:");
                        CustomList<String> all_routes = graph.listAllRoutes();
                        for (int i=0;i<all_routes.size();i++) {
                            System.out.println(all_routes.get(i));
                        }
                        break;
                    case 2:
                        System.out.println("Enter the route that you want to list the stops of:");
                        String choice1 = s.next();
                        CustomList<String> stops = graph.listAllStops(choice1);
                        if (!stops.isEmpty()) {
                            System.out.println("Stops for " + choice1 + ":");
                            for (int i=0;i< stops.size;i++) {
                                System.out.println(stops.get(i));
                            }
                        } else {
                            System.out.println("Route not found or has no stops.");
                        }
                        break;
                    case 3:
                        System.out.println("Enter the stop for which you want to find a route:");
                        String stop = s.next();
                        CustomList<String> routesForStop = graph.findRouteForStop(stop);
                        if (!routesForStop.isEmpty()) {
                            System.out.println("Route(s) for " + stop + ":");
                            for (int i=0;i<routesForStop.size;i++) {
                                System.out.println(routesForStop.get(i));
                            }
                        } else {
                            System.out.println("No routes found for " + stop);
                        }
                        break;
                    case 4:
                        System.out.println("Enter the route that you want the schedule of: ");
                        String choice2 = s.next();
                        graph.viewSchedules(choice2);
                        break;
                    case 5:
                        System.out.println("Enter the route number to track the bus: ");
                        String choice3 = s.next();
                        CustomPriorityQueue<Graph.Schedule> schedules = graph.schedules.get(choice3);
                        if (schedules!=null&&!schedules.isEmpty()) {
                            LocalTime currentTime = LocalTime.now();
                            boolean arrived = false;
                            for (int i = 0; i < schedules.size(); i++) {
                                Graph.Schedule schedule = schedules.elements.get(i);
                                LocalTime scheduledTime = LocalTime.parse(schedule.getTime(),DateTimeFormatter.ofPattern("h:mma"));
                                if (currentTime.isBefore(scheduledTime)) {
                                    if (i==0) {
                                        System.out.println("The bus hasn't departed yet. The bus is expected to depart from: "+schedule.getStop()+" at: "+schedule.getTime());
                                    } else {
                                        System.out.println("The bus is currently at: "+schedules.elements.get(i-1).getStop());
                                    }
                                    break;
                                }
                                if (currentTime.equals(scheduledTime)) {
                                    System.out.println("The bus is currently at: " + schedule.getStop());
                                    arrived = true;
                                    break;
                                }
                            }

                            if (!arrived&&currentTime.isAfter(LocalTime.parse(schedules.elements.get(schedules.size()-1).getTime(),DateTimeFormatter.ofPattern("h:mma")))) {
                                    System.out.println("The bus has reached the destination.");
                                }
                        } else {
                                System.out.println("No schedules found for: " + choice3);
                            }
                        break;
                    case 6:
                        System.out.println("Enter the route number that you would like to see info about: ");
                        String choice4 = s.next();
                        Graph.BusInfo busInfo = graph.getBusInfo(choice4);
                        if (busInfo != null) {
                            System.out.println("Bus Information for Route " + choice4 + ":");
                            System.out.println("Driver Name: " + busInfo.getDriverName());
                            System.out.println("Driver Mobile Number: " + busInfo.getDriverMobileNumber());
                            System.out.println("Bus Number Plate: " + busInfo.getNumberPlate());
                        } else {
                            System.out.println("Bus information not found for route " + choice4);
                        }
                        break;
                    case 7:
                        System.out.println("Exiting....");
                        break;
                    default:
                        System.out.println("Invalid choice");
                }
            } while (choice != 7);
        }

        static class CustomMap<K, V> {
            private static class Entry<K, V> {
                K key;
                V value;

                Entry(K key, V value) {
                    this.key = key;
                    this.value = value;
                }

                public K getKey() {
                    return key;
                }

                public V getValue() {
                    return value;
                }
            }

            private static final int INITIAL_CAPACITY = 16;
            private Entry<K, V>[] entries;
            private int size;

            public CustomMap() {
                this.entries = new Entry[INITIAL_CAPACITY];
                this.size = 0;
            }

            public void put(K key, V value) {
                ensureCapacity();
                entries[size++] = new Entry<>(key, value);
            }

            public Set<K> keySet() {
                Set<K> keySet = new HashSet<>();
                for (int i=0;i<size;i++) {
                    keySet.add(entries[i].key);
                }
                return keySet;
            }
            public Set<Entry<K,V>> entrySet() {
                Set<Entry<K,V>> entrySet = new HashSet<>();
                for (int i=0;i<size;i++) {
                    entrySet.add(entries[i]);
                }
                return entrySet;
            }

            public V get(K key) {
                for (int i = 0; i < size; i++) {
                    if (entries[i].key.equals(key)) {
                        return entries[i].value;
                    }
                }
                return null;
            }

            public boolean containsKey(K key) {
                for (int i = 0; i < size; i++) {
                    if (entries[i].key.equals(key)) {
                        return true;
                    }
                }
                return false;
            }

            public int size() {
                return size;
            }

            private void ensureCapacity() {
                if (size == entries.length) {
                    Entry<K, V>[] newEntries = new Entry[entries.length * 2];
                    System.arraycopy(entries, 0, newEntries, 0, entries.length);
                    entries = newEntries;
                }
            }
        }

        static class Graph {
            private CustomMap<String, CustomList<Edge>> adjacencyList;
            private CustomMap<String, AVLTree> routeTrees;
            private CustomMap<String, CustomPriorityQueue<Schedule>> schedules;
            private CustomMap<String, BusInfo> busInfoMap;
            private File driverInfoFile;
            private File stopsFile;
            private File routesFile;
            private File schedulesFile;

            public Graph() {
                this.adjacencyList = new CustomMap<>();
                this.routeTrees = new CustomMap<>();
                this.schedules = new CustomMap<>();
                this.busInfoMap = new CustomMap<>();
                this.stopsFile = new File("C:\\Users\\Hp\\IdeaProjects\\Project1\\out\\production\\Project1\\stopsFile.txt");
                this.routesFile = new File("C:\\Users\\Hp\\IdeaProjects\\Project1\\out\\production\\Project1\\routesFile.txt");
                this.schedulesFile = new File("C:\\Users\\Hp\\IdeaProjects\\Project1\\out\\production\\Project1\\schedules.txt");
                this.driverInfoFile = new File("C:\\Users\\Hp\\IdeaProjects\\Project1\\out\\production\\Project1\\driverInfoFile.txt");
                loadStopsandRoutes();
                loadSchedules();
                loadBusInfo();
            }

            private void loadBusInfo() {
                try {
                    BufferedReader reader = new BufferedReader(new FileReader(driverInfoFile));
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String[] parts = line.split(",");
                        if (parts.length == 4) {
                            String route = parts[0].trim();
                            String driverName = parts[1].trim();
                            String driverMobileNumber = parts[2].trim();
                            String numberPlate = parts[3].trim();
                            busInfoMap.put(route, new BusInfo(driverName, driverMobileNumber, numberPlate));
                        }
                    }
                } catch (IOException e) {
                    System.out.println("Error reading bus info from file." + e.getMessage());
                }
            }

            public BusInfo getBusInfo(String route) {
                return busInfoMap.get(route);
            }


            private void loadSchedules() {
                try (BufferedReader reader = new BufferedReader(new FileReader(schedulesFile))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String[] parts = line.split(",");
                        if (parts.length == 3) {
                            String route = parts[0].trim();
                            String stop = parts[1].trim();
                            String time = parts[2].trim();
                            addSchedule(route, stop, time);
                        }
                    }
                } catch (IOException e) {
                    System.err.println("Error reading schedules file: " + e.getMessage());
                }
            }

            public void addSchedule(String route, String stop, String time) {
                if (!schedules.containsKey(route)) {
                    schedules.put(route, new CustomPriorityQueue<>(Comparator.comparing(Schedule::getTime)));
                }
                schedules.get(route).add(new Schedule(stop, time));
            }


            public void viewSchedules(String route) {
                CustomPriorityQueue<Schedule> scheduleQueue = schedules.get(route);
                if (scheduleQueue != null && !scheduleQueue.isEmpty()) {
                    System.out.println("Schedules for " + route + ":");
                    for (int i=0;i<scheduleQueue.size();i++) {
                        Schedule schedule = scheduleQueue.elements.get(i);
                        System.out.println("Stop: " + schedule.getStop() + ", Time: " + schedule.getTime());
                    }
                } else {
                    System.out.println("No schedules found for " + route);
                }
            }

            private static class BusInfo {
                private String driverName;
                private String driverMobileNumber;
                private String numberPlate;

                public BusInfo(String driverName, String driverMobileNumber, String numberPlate) {
                    this.driverName = driverName;
                    this.driverMobileNumber = driverMobileNumber;
                    this.numberPlate = numberPlate;
                }

                public String getDriverName() {
                    return driverName;
                }

                public String getDriverMobileNumber() {
                    return driverMobileNumber;
                }

                public String getNumberPlate() {
                    return numberPlate;
                }
            }

            private static class Schedule {
                private String stop;
                private String time;

                public Schedule(String stop, String time) {
                    this.stop = stop;
                    this.time = time;
                }

                public String getStop() {
                    return stop;
                }

                public String getTime() {
                    return time;
                }
            }

            private void loadStopsandRoutes() {
                try {
                    if (stopsFile.exists()) {
                        BufferedReader reader = new BufferedReader(new FileReader(stopsFile));
                        String line;
                        while ((line = reader.readLine()) != null) {
                            Scanner scanner = new Scanner(line);
                            scanner.useDelimiter(",");
                            String route = scanner.next();
                            if (!routeTrees.containsKey(route)) {
                                routeTrees.put(route, new AVLTree());
                            }
                            AVLTree tree = routeTrees.get(route);
                            while (scanner.hasNext()) {
                                String stop = scanner.next();
                                tree.insert(stop);
                            }
                            scanner.close();
                        }
                        reader.close();
                    }
                    if (routesFile.exists()) {
                        BufferedReader reader = new BufferedReader(new FileReader(routesFile));
                        String line;
                        while ((line = reader.readLine()) != null) {
                            String[] parts = line.split(",");
                            adjacencyList.put(parts[0], new CustomList<>());
                            for (int i = 1; i < parts.length; i++) {
                                adjacencyList.get(parts[0]).add(new Edge(parts[i], 1));
                            }
                        }
                        reader.close();
                    }
                } catch (IOException e) {
                    System.out.println("Error loading stops and routes: " + e.getMessage());
                }
            }

            private void saveStopsAndRoutes() {
                try {
                    BufferedWriter stopsWriter = new BufferedWriter(new FileWriter(stopsFile));
                    for (CustomMap.Entry<String,AVLTree> entry:routeTrees.entrySet()) {
                        AVLTree tree = entry.getValue();
                        CustomList<String> stops = tree.getStops();
                        for (int i=0;i<stops.size();i++) {
                            stopsWriter.write(entry.getKey() + "," + stops.get(i) + "\n");
                        }
                    }
                    stopsWriter.close();
                    BufferedWriter routesWriter = new BufferedWriter(new FileWriter(routesFile));
                    for (CustomMap.Entry<String,CustomList<Edge>> entry:adjacencyList.entrySet()) {
                        CustomList<Edge> edges = entry.getValue();
                        routesWriter.write(entry.getKey());
                        for (int i=0;i<edges.size();i++) {
                            routesWriter.write("," + edges.get(i).destination);
                        }
                        routesWriter.write("\n");
                    }
                    routesWriter.close();
                } catch (IOException e) {
                    System.out.println("Error saving stops and routes: " + e.getMessage());
                }
            }

            public void addVertex(String vertex) {
                if (!adjacencyList.containsKey(vertex)) {
                    adjacencyList.put(vertex, new CustomList<>());
                    saveStopsAndRoutes();
                }
            }

            public void addEdge(String source, String destination, int weight) {
                adjacencyList.get(source).add(new Edge(destination, weight));
                adjacencyList.get(destination).add(new Edge(source, weight));
                saveStopsAndRoutes();
            }

            public CustomList<Edge> getEdges(String vertex) {
                return adjacencyList.get(vertex);
            }

            public Set<String> getVertices() {
                return adjacencyList.keySet();
            }

            public CustomList<String> listAllRoutes() {
                CustomList<String> allVertices = new CustomList<>();
                for (String vertex : adjacencyList.keySet()) {
                    allVertices.add(vertex);
                }
                return allVertices;
            }

            public CustomList<String> listAllStops(String route) {
                AVLTree tree = routeTrees.get(route);
                return (tree != null) ? tree.getStops() : new CustomList<>();
            }

            @Override
            public String toString() {
                StringBuilder sb = new StringBuilder();
                for (CustomMap.Entry<String,CustomList<Edge>> entry:adjacencyList.entrySet()) {
                    sb.append(entry.getKey()).append(": ");
                    CustomList<Edge> edges = entry.getValue();
                    for (int i=0;i<edges.size();i++) {
                        Edge edge = edges.get(i);
                        sb.append("(").append(edge.destination).append(", ").append(edge.weight).append(") ");
                    }
                    sb.append("\n");
                }
                return sb.toString();
            }

            private static class Edge {
                private String destination;
                private int weight;

                public Edge(String destination, int weight) {
                    this.destination = destination;
                    this.weight = weight;
                }
            }

            public CustomList<String> findRouteForStop(String stop) {
                CustomList<String> routes = new CustomList<>();
                for (CustomMap.Entry<String, AVLTree> entry : routeTrees.entrySet()) {
                    AVLTree tree = entry.getValue();
                    if (tree.getStops().contains(stop)) {
                        routes.add(entry.getKey());
                    }
                }
                return routes;
            }
        }

        public static class AVLTree {
            private class Node {
                String data;
                Node left, right;
                int height;

                Node(String data) {
                    this.data = data;
                    this.height = 1;
                }
            }

            private Node root;

            private int height(Node node) {
                if (node == null) return 0;
                return node.height;
            }

            private int getBalance(Node node) {
                if (node == null) return 0;
                return height(node.left) - height(node.right);
            }

            private Node rotateRight(Node y) {
                Node x = y.left;
                Node T = x.right;

                x.right = y;
                y.left = T;

                y.height = Math.max(height(y.left), height(y.right)) + 1;
                x.height = Math.max(height(x.left), height(x.right)) + 1;

                return x;
            }

            private Node rotateLeft(Node x) {
                Node y = x.right;
                Node T = y.left;

                y.left = x;
                x.right = T;

                x.height = Math.max(height(x.left), height(x.right)) + 1;
                y.height = Math.max(height(y.left), height(y.right)) + 1;

                return y;
            }

            public void insert(String data) {
                root = insertRec(root, data);
            }

            private Node insertRec(Node node, String data) {
                if (node == null) return new Node(data);

                if (data.compareTo(node.data) < 0) {
                    node.left = insertRec(node.left, data);
                } else if (data.compareTo(node.data) > 0) {
                    node.right = insertRec(node.right, data);
                } else {
                    return node;
                }

                node.height = 1 + Math.max(height(node.left), height(node.right));

                int balance = getBalance(node);

                if (balance > 1 && data.compareTo(node.left.data) < 0) {
                    return rotateRight(node);
                }

                if (balance < -1 && data.compareTo(node.right.data) > 0) {
                    return rotateLeft(node);
                }

                if (balance > 1 && data.compareTo(node.left.data) > 0) {
                    node.left = rotateLeft(node.left);
                    return rotateRight(node);
                }

                if (balance < -1 && data.compareTo(node.right.data) < 0) {
                    node.right = rotateRight(node.right);
                    return rotateLeft(node);
                }

                return node;
            }

            public CustomList<String> getStops() {
                CustomList<String> stops = new CustomList<>();
                getStopsRec(root, stops);
                return stops;
            }

            private void getStopsRec(Node node, CustomList<String> stops) {
                if (node != null) {
                    stops.add(node.data);
                    getStopsRec(node.left, stops);
                    getStopsRec(node.right, stops);
                }
            }
        }
    }
}