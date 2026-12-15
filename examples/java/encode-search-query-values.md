# Preserve a literal plus sign in a Java search request

A catalog client sends `q=C++ & Spring` and `city=São Paulo` to a search endpoint that reads form-encoded query parameters. In this format a raw `+` decodes to a space, and `&` separates fields. Encode each value with UTF-8 before joining the fields.

Paste this example into JShell on JDK 11 or later.

```java
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

String term = URLEncoder.encode("C++ & Spring", StandardCharsets.UTF_8);
String city = URLEncoder.encode("São Paulo", StandardCharsets.UTF_8);
URI search = URI.create("https://catalog.example/search?q=" + term + "&city=" + city);
System.out.println(search.getRawQuery());
```

Expected output

```text
q=C%2B%2B+%26+Spring&city=S%C3%A3o+Paulo
```

Each literal plus in `C++` becomes `%2B`. The ampersand in the search term becomes `%26`, leaving one raw `&` between the fields. The `ã` in the city name takes two UTF-8 bytes, `C3 A3`.

On the receiving side, split the raw query into fields first, then form-decode each value once. The two values round-trip to `C++ & Spring` and `São Paulo`.

[Java URLEncoder API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/net/URLEncoder.html)
