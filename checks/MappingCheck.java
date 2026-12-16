import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.session.Configuration;

class MappingCheck {
    public static void main(String[] args) throws Exception {
        var config = new Configuration();
        try (var paths = Files.walk(Path.of("src/main/resources/mapper"))) {
            for (Path file : paths.filter(p -> p.toString().endsWith("Mapper.xml")).toList()) {
                try (var xml = Files.newInputStream(file)) {
                    new XMLMapperBuilder(xml, config, file.toString(), config.getSqlFragments()).parse();
                }
            }
        }
        var names = config.getResultMapNames().stream().filter(n -> n.contains(".")).toList();
        if (names.size() != 9) throw new AssertionError(names);
        for (var name : names) {
            var map = config.getResultMap(name);
            var type = config.getReflectorFactory().findForClass(map.getType());
            for (var field : map.getResultMappings()) {
                if (!type.hasGetter(field.getProperty()) || !type.hasSetter(field.getProperty())) {
                    throw new AssertionError(name + "." + field.getProperty());
                }
            }
        }
        System.out.println("MyBatis loaded 9 result maps and verified accessors");
    }
}
