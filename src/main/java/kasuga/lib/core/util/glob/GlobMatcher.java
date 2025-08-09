package kasuga.lib.core.util.glob;

import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class GlobMatcher {

    // Use JDK PathMatcher to leverage built-in glob support (including ** and *)
    private final FileSystem fileSystem = FileSystems.getDefault();
    private final String separator = fileSystem.getSeparator();
    private final List<PathMatcher> pathMatchers;

    public GlobMatcher(List<List<String>> patterns){
        Objects.requireNonNull(patterns, "patterns must not be null");
        this.pathMatchers = new ArrayList<>();
        for (List<String> pattern : patterns) {
            if (pattern == null || pattern.isEmpty()) continue;
            String joined = String.join(separator, pattern);
            PathMatcher matcher = fileSystem.getPathMatcher("glob:" + joined);
            this.pathMatchers.add(matcher);
        }
    }

    public List<List<String>> match(
            Function<List<String>, List<String>> listProvider,
            Predicate<List<String>> willNext,
            boolean next,
            GlobTreeNode currentNode,
            LinkedList<String> currentPath
    ){
        // Keep signature-compatible with the original recursive method. We ignore the old tree node and currentPath here.
        if (!next) return List.of();
        return match(listProvider, willNext);
    }

    public List<List<String>> match(Function<List<String>, List<String>> listProvider, Predicate<List<String>> willNext){
        Deque<List<String>> stack = new ArrayDeque<>();
        List<List<String>> result = new ArrayList<>();
        stack.push(List.of());
        while(!stack.isEmpty()){
            List<String> path = stack.pop();
            if (matches(path)) {
                result.add(new ArrayList<>(path));
            }
            if (!willNext.test(path)) continue;
            List<String> entries = listProvider.apply(path);
            if (entries == null || entries.isEmpty()) continue;
            for (String entry : entries){
                LinkedList<String> nextPath = new LinkedList<>(path);
                nextPath.add(entry);
                stack.push(nextPath);
            }
        }
        return result;
    }

    public List<List<String>> collect(Stream<List<String>> fileEntries) {
        return fileEntries.filter(this::matches).toList();
    }

    private boolean matches(List<String> entry){
        if (entry == null || entry.isEmpty()) return false;
        Path path = Path.of("", entry.toArray(new String[0]));
        for (PathMatcher matcher : pathMatchers) {
            if (matcher.matches(path)) return true;
        }
        return false;
    }
}
