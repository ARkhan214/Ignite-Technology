//module com.example.ignite {
//    requires javafx.controls;
//    requires javafx.fxml;
//
//
//    opens com.example.ignite to javafx.fxml;
//    exports com.example.ignite;
//}

module com.example.ignite {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;      // SQL এবং Database কানেকশনের জন্য এটি অবশ্যই লাগবে
    requires java.desktop;  // যদি কোনো ইন্টারনাল নেটওয়ার্কিং লাইব্রেরি লাগে

    // FXML যাতে আপনার কন্ট্রোলার ফাইলগুলো এক্সেস করতে পারে
    opens com.example.ignite.controller to javafx.fxml;
    opens com.example.ignite.model to javafx.base; // TableView ব্যবহারের জন্য লাগবে

    exports com.example.ignite;
    exports com.example.ignite.controller;
    exports com.example.ignite.model;
}