package com.cwg.egaming.domain.util.core;

import java.io.Serializable;
import java.time.ZonedDateTime;

public interface AbstractEntity<PK extends Serializable> {
	
	
	/**
     * @return the primary key as String
     */
   // public String getIdx();
    
    /**
     * 
     * @return
     */
    public PK getPk();
    
    
	public String getIde();

    /**
     * Helper method to know whether the primary key is set or not.
     * @return true if the primary key is set, false otherwise
     */
    public boolean isIdSet();
    

	public String getCreatedBy(); 


	public void setCreatedBy(String createdBy); 


//	public Date getCreatedDate();
	public ZonedDateTime getCreatedDate();


//	public void setCreatedDate(Date createdDate);
	public void setCreatedDate(ZonedDateTime createdDate);


	public String getLastModifiedBy(); 


	public void setLastModifiedBy(String lastModifiedBy);


//	public Date getLastModifiedDate();
	public ZonedDateTime getLastModifiedDate();


//	public void setLastModifiedDate(Date lastModifiedDate);
	public void setLastModifiedDate(ZonedDateTime lastModifiedDate);

}
