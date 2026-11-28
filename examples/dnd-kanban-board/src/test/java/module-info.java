module com.example.kanban.tests {
    requires com.example.kanban;
    requires org.junit.jupiter.api;

    opens com.example.kanban.tests to org.junit.platform.commons;
}
