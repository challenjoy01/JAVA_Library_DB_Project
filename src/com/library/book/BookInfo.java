package com.library.book;

public class BookInfo {
	private String isbn;
    private String title;
    private String author;
    private String publisher;
    
    private int seriesInfo;
    private int totalCount;
	private int availableCount;
	
	public BookInfo(String isbn, String title, String author, String publisher,
					int seriesInfo, int totalCount, int availableCount) {
		this.isbn = isbn;
		this.title = title;
		this.author = author;
		this.publisher = publisher;
		this.seriesInfo = seriesInfo;
		this.totalCount = totalCount;
		this.availableCount = availableCount;
	}
    
	public String getIsbn() {
		return isbn;
	}

	public String getTitle() {
		return title;
	}

	public String getAuthor() {
		return author;
	}

	public String getPublisher() {
		return publisher;
	}

	public int getSeriesInfo() {
		return seriesInfo;
	}

	public int getTotalCount() {
	    return totalCount;
	}

	public int getAvailableCount() {
	    return availableCount;
	}
}