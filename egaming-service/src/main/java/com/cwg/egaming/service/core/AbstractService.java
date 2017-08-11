package com.cwg.egaming.service.core;

import com.cwg.egaming.service.config.CurrentAppUserDto;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: July 7/23/2016 1:50 AM
 */
@Transactional
public interface AbstractService<T, PK extends Serializable> {
	

	T saveNew(final T entity, final CurrentAppUserDto domainUser)throws Exception;
	
	List<T> saveNew(final List<T> entity, final CurrentAppUserDto domainUser)throws Exception;
	
	T saveUpdate(final T entity, final CurrentAppUserDto domainUser)throws Exception ;
	
	void saveUpdate(final List<T> entity, final CurrentAppUserDto domainUser)throws Exception;
	
	T delete(T entity);

	int deleteAll();
	
	void delete(List<T> entities);
		
	@Transactional(readOnly = true)
	T findByID(PK id);
	
	@Transactional(readOnly = true)
	boolean exists(PK id);
	
	@Transactional(readOnly = true)
	Long countLong();
	
	@Transactional(readOnly = true)
	T findByEntity(T entity);

	@Transactional(readOnly = true)
	List<T> findAll();

	@Transactional(readOnly = true)
	T findByIDWithRef(PK id);


}
