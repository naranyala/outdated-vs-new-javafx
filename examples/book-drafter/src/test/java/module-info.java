module com.example.bookdrafter.tests {
    requires com.example.bookdrafter;
    requires org.junit.jupiter.api;

    opens com.example.bookdrafter.tests to org.junit.platform.commons;
}
