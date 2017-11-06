package com.cwg.egaming.service.core;


import com.cwg.egaming.domain.util.core.AbstractEntity;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: July 7/23/2016 1:50 AM
 */
@Transactional
public abstract class AbstractServiceImpl<T extends AbstractEntity<PK>, PK extends Serializable> {

	private static final org.slf4j.Logger log = LoggerFactory.getLogger(AbstractServiceImpl.class);

	@Autowired
	protected JpaRepository<T, PK> getDao;

	protected Class<T> type;

    /**
     * This constructor needs the real type of the generic 
     * type T so it can be given to the {@link EntityManager}.
     */
    public AbstractServiceImpl(Class<T> type) {
        this.type = type;
    }

	private T enrichEntity(final T entity, CurrentAppUserDto domainUser) {
		T resp = null;

		log.debug("about enriching entity");

		/**
		 * IF USER ACCOUNT IS NULL PLEASE DEFAULT TO a@a.com
		 * TODO: FOR DEVELOPMENT PURPOSES ONLY
		 */
		if(domainUser==null) domainUser = new CurrentAppUserDto("a@a.com","password", AuthorityUtils.NO_AUTHORITIES, "SYSTEM");

		log.debug("domainUser {}",domainUser);
		if ((entity != null)){
			entity.setCreatedBy(domainUser.getCurrentUserId());
			//entity.setCreatedDate(new Date());
			resp = entity;
		}else {
			log.error("Entity ID not set, or Entity is Null");
		}
		log.debug("finished enriching entity");

		return resp;
	}
	
	private List<T> enrichEntity(final List<T> entityList, final CurrentAppUserDto userAccount) {
		log.debug("about enriching entity");
		List<T> array = new ArrayList<T>();

		entityList.stream().filter(t -> (t != null)).forEach(t -> {

			array.add(enrichEntity(t, userAccount));

		});
		log.debug("finished enriching entity");

		return array;
	}
	
	
	public T saveNew(final T entity,final CurrentAppUserDto userAccount) throws Exception {
		log.debug("about saving entity");
		T resp = null;
		T enrEntity = enrichEntity(entity,userAccount);
		
		if(enrEntity != null) {
			try {
				resp = getDao.save(entity);
				getDao.flush();
			}  catch (Exception e) {
				log.error(e.getMessage(), e);
				throw e;
			}	
		}
		log.debug("finished saving entity");
		return resp;
	}
	
	
	public List<T> saveNew(final List<T> entityList, CurrentAppUserDto userAccount) throws Exception {
		log.debug("about saving entity");
		List<T> tList = null;
		try {

			List<T> array = enrichEntity(entityList, userAccount);
			getDao.save(array);
			getDao.flush();
			tList = array;
			
		} catch (PersistenceException e) {
		} catch (Exception e) {
			throw e;
		}finally {
			log.debug("finished saving entity");
		}
		return tList;
	}
	
	
	public T saveUpdate(final T entity, CurrentAppUserDto userAccount) throws Exception{
		try {
			/**
			 * IF USER ACCOUNT IS NULL PLEASE DEFAULT TO a@a.com
			 * TODO: FOR DEVELOPMENT PURPOSES ONLY
			 */
			if(userAccount==null) userAccount = new CurrentAppUserDto("a@a.com","password", AuthorityUtils.NO_AUTHORITIES, "SYSTEM");

			if((entity != null) && (entity.isIdSet())) {
				entity.setLastModifiedBy(userAccount.getCurrentUserId());
				//entity.setLastModifiedDate(new Timestamp(new Date().getTime()));
				getDao.save(entity);
			}	
			return getDao.findOne(entity.getPk());
		} catch (PersistenceException e) {
			
		} catch (Exception e) {
		}
		return null;
	}
	
	
	
	public void saveUpdate(final List<T> entityList,final CurrentAppUserDto userAccount) throws Exception{
		try {
			List<T> newList = new ArrayList<T>();
			if((entityList != null) && (!entityList.isEmpty())) {
				for(T entity : entityList) {
					entity.setLastModifiedBy(userAccount.getCurrentUserId());
					//entity.setModifiedDate(new Timestamp(new Date().getTime()));
					newList.add(entity);
				}
			}
			getDao.save(newList);
		} catch (PersistenceException e) {
			
		} catch (Exception e) {
			
		}
	}
	

	
	public T delete(T entity) {
		getDao.delete(entity);
		return getDao.findOne(entity.getPk());
	}

	public int deleteAll() {
		int size = findAll().size();

		for (T element : findAll()) {
			delete(element);
		}
		return size;
	}
	
	public void delete(List<T> entities) {
		getDao.delete(entities);
	}
	
	public boolean exists(PK id) {
		return getDao.exists(id);
	}
	
	@Transactional(readOnly = true)
	public Long countLong() {
		return getDao.count();
	}

	@Transactional(readOnly = true)
	public Integer countInt() {
		return  countLong().intValue();
	}
	

	@Transactional(readOnly = true)
	public T findByID(PK id) {
		return getDao.findOne(id);
	}
	
	@Transactional(readOnly = true)
	public T findByEntity(T entity) {
		return getDao.findOne(entity.getPk());
	}

	public List<T> findAll() {
		return getDao.findAll();
	}

//	public List<T> findAllPaged(int rowStartIdx, int rowCount) {
//
//		Pageable p =
//		getDao.findAll(null, null,null);
//		return getDao.findAll(rowStartIdx, rowCount);
//	}
//
//	public T findOnePaged(int rowStartIdx) {
//		List<T> x = getDao.findAll(rowStartIdx, 1);
//		if((x != null) && (!x.isEmpty())) {
//			return x.get(0);
//		}else {
//			return null;
//		}
//	}
//
//	public List<T> findByProperty(String propertyName,	Object value,  int rowStart, int rowCount) {
//		return getDao.findByProperty(propertyName, value, rowStart,rowCount);
//	}

}
