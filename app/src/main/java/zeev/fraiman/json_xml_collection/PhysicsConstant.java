package zeev.fraiman.json_xml_collection;

import java.util.Objects;

public class PhysicsConstant {
    private final String symbol;
    private final String name;
    private final String value;
    private final String unit;
    private final String category;
    private final String pack;
    private final String germanName;

    public PhysicsConstant(
            String symbol,
            String name,
            String value,
            String unit,
            String category,
            String pack,
            String germanName
    ) {
        this.symbol = Objects.requireNonNullElse(symbol, "");
        this.name = Objects.requireNonNullElse(name, "");
        this.value = Objects.requireNonNullElse(value, "");
        this.unit = Objects.requireNonNullElse(unit, "");
        this.category = Objects.requireNonNullElse(category, "");
        this.pack = Objects.requireNonNullElse(pack, "");
        this.germanName = Objects.requireNonNullElse(germanName, "");
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public String getValue() {
        return value;
    }

    public String getUnit() {
        return unit;
    }

    public String getCategory() {
        return category;
    }

    public String getPack() {
        return pack;
    }

    public String getGermanName() {
        return germanName;
    }

    public String getFormattedValueHtml() {
        String formatted = value
                .replace("*10^", " &#215; 10^")
                .replaceAll("10\\^([+-]?\\d+)", "10<sup>$1</sup>");
        if (unit.isEmpty()) {
            return formatted;
        }
        return formatted + " " + unit;
    }
}
