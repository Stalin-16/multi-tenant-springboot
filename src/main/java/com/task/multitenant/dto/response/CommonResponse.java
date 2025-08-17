package com.task.multitenant.dto.response;

import org.springframework.data.domain.Page;

public class CommonResponse {
	private int status;
	private Object data;
	private String message;
	private String devMessage;


	    public static PagenatedResponseDto ofPage(int status, String message, Page<?> pageData) {
        PagenatedResponseDto response = new PagenatedResponseDto();
        response.setStatus(status);
        response.setMessage(message);
        response.setData(pageData.getContent());
        response.setPage(pageData.getNumber());
        response.setSize(pageData.getSize());
        response.setTotalElements(pageData.getTotalElements());
        response.setTotalPages(pageData.getTotalPages());
        response.setLast(pageData.isLast());
        return response;
    }

	public String getDevMessage() {
		return devMessage;
	}

	public void setDevMessage(String devMessage) {
		this.devMessage = devMessage;
	}

	private boolean error;

	public boolean isError() {
		return error;
	}

	public void setError(boolean error) {
		this.error = error;
	}

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}

	public Object getData() {
		return data;
	}

	public void setData(Object data) {
		this.data = data;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

}

