package com.example.booklibrary.service;

import com.example.booklibrary.exception.BookNotFoundException;
import com.example.booklibrary.model.Book;
import com.example.booklibrary.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public Book createBook(Book book) {
        validatePublishedDate(book.getPublishedDate());
        return repository.save(book);
    }

    public List<Book> getAllBooks() {
        return repository.findAll();
    }

    public Book getBookById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Book not found with id " + id));
    }

    public Book updateBook(Long id, Book bookDetails) {
        Book book = getBookById(id);

        if (bookDetails.getTitle() != null) book.setTitle(bookDetails.getTitle());
        if (bookDetails.getAuthor() != null) book.setAuthor(bookDetails.getAuthor());
        if (bookDetails.getGenre() != null) book.setGenre(bookDetails.getGenre());
        if (bookDetails.getPublishedDate() != null) {
            validatePublishedDate(bookDetails.getPublishedDate());
            book.setPublishedDate(bookDetails.getPublishedDate());
        }
        if (bookDetails.getAvailabilityStatus() != null) book.setAvailabilityStatus(bookDetails.getAvailabilityStatus());

        return repository.save(book);
    }

    public void deleteBook(Long id) {
        Book book = getBookById(id);
        repository.delete(book);
    }

    private void validatePublishedDate(LocalDate date) {
        if (date != null && date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Published date cannot be in the future");
        }
    }
}
