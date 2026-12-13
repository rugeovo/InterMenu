package github.rugeovo.intermenu.api.extension;

@FunctionalInterface
public interface PlaceholderResolver {
    /** 返回 null 时替换为空字符串。 */
    String resolve(PlaceholderRequest request);
}
