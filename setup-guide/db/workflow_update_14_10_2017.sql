CREATE TABLE `e_gaming`.`workflow_type` (
  `id` VARCHAR(40) NOT NULL,
  `name` VARCHAR(100) NOT NULL,
  `label` VARCHAR(255) NULL,
  `enabled` TINYINT(1) NULL,
  `status` CHAR(1) NULL DEFAULT NULL,
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NOT NULL,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE INDEX `name_UNIQUE` (`name` ASC));


CREATE TABLE `e_gaming`.`workflow` (
  `id` VARCHAR(40) NOT NULL,
  `name` VARCHAR(255) NULL,
  `document_type_id` VARCHAR(40) NULL,
  `status` CHAR(1) NULL DEFAULT NULL,
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NOT NULL,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE INDEX `name_UNIQUE` (`name` ASC),
  INDEX `fk_workflow_1_idx` (`document_type_id` ASC),
  CONSTRAINT `fk_workflow_1`
    FOREIGN KEY (`document_type_id`)
    REFERENCES `e_gaming`.`policy_type` (`id`)
    ON DELETE CASCADE
    ON UPDATE CASCADE);

CREATE TABLE `e_gaming`.`workflow_actions` (
  `id` VARCHAR(40) NOT NULL,
  `workflow_id` VARCHAR(40) NULL,
  `workflow_type_id` VARCHAR(40) NULL,
  `step_value` INT(3) NULL,
  `label` VARCHAR(100) NOT NULL,
  `status` CHAR(1) NULL DEFAULT NULL,
  `checksum` VARCHAR(255) NULL DEFAULT NULL,
  `created_by` VARCHAR(40) NOT NULL,
  `last_modified_by` VARCHAR(40) NULL DEFAULT NULL,
  `created_date` DATETIME NOT NULL,
  `last_modified_date` DATETIME NULL DEFAULT NULL,
  `version` BIGINT(20) NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  INDEX `fk_workflow_actions_1_idx` (`workflow_id` ASC),
  INDEX `fk_workflow_actions_2_idx` (`workflow_type_id` ASC),
  CONSTRAINT `fk_workflow_actions_1`
    FOREIGN KEY (`workflow_id`)
    REFERENCES `e_gaming`.`workflow` (`id`)
    ON DELETE CASCADE
    ON UPDATE CASCADE,
  CONSTRAINT `fk_workflow_actions_2`
    FOREIGN KEY (`workflow_type_id`)
    REFERENCES `e_gaming`.`workflow_type` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION);

ALTER TABLE `e_gaming`.`application_form` 
ADD COLUMN `application_state_id` VARCHAR(40) NULL COMMENT 'This state is derived from the workflow action' AFTER `applicant_id`,
ADD COLUMN `application_state_description` VARCHAR(100) NULL AFTER `application_state_id`;

INSERT INTO `e_gaming`.`workflow_type` (`id`, `name`, `label`, `enabled`, `status`, `created_by`, `created_date`, `version`) VALUES ('533BCA523F6E4C7AA409E60AC7CD8474', 'PAYMENT', 'Payment', '1', 'N', 'SYSTEM', '2017-10-10', '0');
INSERT INTO `e_gaming`.`workflow_type` (`id`, `name`, `label`, `enabled`, `status`, `created_by`, `created_date`, `version`) VALUES ('692BB853C3A74E42B22B1905C9806A46', 'REVIEW', 'Review', '1', 'N', 'SYSTEM', '2017-10-10', '0');
INSERT INTO `e_gaming`.`workflow_type` (`id`, `name`, `label`, `enabled`, `status`, `created_by`, `created_date`, `version`) VALUES ('6EEC17803CEA493AB4A057EAB71EF362', 'APPROVAL', 'Approval', '1', 'N', 'SYSTEM', '2017-10-10', '0');
INSERT INTO `e_gaming`.`workflow_type` (`id`, `name`, `label`, `enabled`, `status`, `created_by`, `created_date`, `version`) VALUES ('DF3E26533C6E4281B81784FAA6606F74', 'ISSUANCE', 'Certificate Issue', '1', 'N', 'SYSTEM', '2017-10-10', '0');





