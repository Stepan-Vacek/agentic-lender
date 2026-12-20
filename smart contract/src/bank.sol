// SPDX-License-Identifier:MIT
pragma solidity ^0.9;




contract bank{
    //variables
    mapping(address => uint256) private status;
    mapping(address => uint256) private date;
    mapping(address => uint256) private caseId;
    //events 

    //errors
    function setStatus(string memory stat) public {}
    function setDate()public{} 
    function setCaseID()public{}
}

//i'd assume it's like the 
//actual decision (approved, denied, approved conditionally) 
//loan value 
//loan term 
//case id